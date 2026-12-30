'use strict';

const ENDPOINTS = {
  microsoft: 'https://login.microsoftonline.com/consumers/oauth2/v2.0',
  xbox: 'https://user.auth.xboxlive.com/user/authenticate',
  xsts: 'https://xsts.auth.xboxlive.com/xsts/authorize',
  minecraft: 'https://api.minecraftservices.com'
};
const SCOPE = 'XboxLive.signin offline_access';

const XBOX_PROBLEMS = {
  2148916233: 'This Microsoft account has no Xbox profile yet. Create one at xbox.com and try again',
  2148916235: 'Xbox Live is not available in your country',
  2148916236: 'This account needs an age check at xbox.com',
  2148916237: 'This account needs an age check at xbox.com',
  2148916238: 'This is a child account. An adult has to add it to a Microsoft family first'
};

/** `signedOut` means that the stored sign-in is no longer valid. Messages never contain tokens. */
class AuthError extends Error {
  constructor(message, signedOut = false) {
    super(message);
    this.signedOut = signedOut;
  }
}

/** Microsoft's device code login: the password is only ever typed on Microsoft's own page. */
class Auth {
  constructor(clientId, endpoints = ENDPOINTS, wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms))) {
    this.clientId = clientId;
    this.endpoints = endpoints;
    this.wait = wait;
  }

  async request(url, options) {
    let response;
    try {
      response = await fetch(url, { signal: AbortSignal.timeout(30_000), ...options });
    } catch {
      throw new AuthError(`${new URL(url).host} could not be reached`);
    }
    const body = await response.json().catch(() => ({}));
    return { status: response.status, body };
  }

  form(path, values) {
    return this.request(`${this.endpoints.microsoft}/${path}`, { method: 'POST', body: new URLSearchParams({ client_id: this.clientId, ...values }) });
  }

  json(url, body) {
    return this.request(url, { method: 'POST', headers: { 'Content-Type': 'application/json', Accept: 'application/json' }, body: JSON.stringify(body) });
  }

  /** Returns {userCode, url, finish(isCancelled)}; finish waits for the user and resolves to an account. */
  async begin() {
    const { status, body } = await this.form('devicecode', { scope: SCOPE });
    if (status !== 200) throw new AuthError('Microsoft did not accept this launcher');
    return { userCode: body.user_code, url: body.verification_uri, finish: (isCancelled) => this.poll(body, isCancelled) };
  }

  async poll(code, isCancelled = () => false) {
    let interval = code.interval || 5;
    const end = Date.now() + code.expires_in * 1000;
    while (Date.now() < end) {
      await this.wait(interval * 1000);
      if (isCancelled()) return null;
      const { status, body } = await this.form('token', { grant_type: 'urn:ietf:params:oauth:grant-type:device_code', device_code: code.device_code });
      if (status === 200) return this.minecraft(body);
      if (body.error === 'slow_down') interval += 5;
      else if (body.error === 'authorization_declined') throw new AuthError('The login was declined');
      else if (body.error !== 'authorization_pending') break;
    }
    throw new AuthError('The login timed out');
  }

  async refresh(refreshToken) {
    const { status, body } = await this.form('token', { grant_type: 'refresh_token', refresh_token: refreshToken, scope: SCOPE });
    if (status === 400 || status === 401) throw new AuthError('Please sign in again', true);
    if (status !== 200) throw new AuthError('Microsoft could not renew the login');
    return this.minecraft(body);
  }

  /** Microsoft token, to Xbox, to Minecraft, to the player's profile. */
  async minecraft(tokens) {
    const xbox = await this.json(this.endpoints.xbox, {
      Properties: { AuthMethod: 'RPS', SiteName: 'user.auth.xboxlive.com', RpsTicket: `d=${tokens.access_token}` },
      RelyingParty: 'http://auth.xboxlive.com',
      TokenType: 'JWT'
    });
    if (xbox.status !== 200) throw new AuthError('Xbox Live did not accept the login');
    const xsts = await this.json(this.endpoints.xsts, {
      Properties: { SandboxId: 'RETAIL', UserTokens: [xbox.body.Token] },
      RelyingParty: 'rp://api.minecraftservices.com/',
      TokenType: 'JWT'
    });
    if (xsts.status !== 200) throw new AuthError(XBOX_PROBLEMS[xsts.body.XErr] || 'Xbox Live did not accept the login');
    const login = await this.json(`${this.endpoints.minecraft}/authentication/login_with_xbox`, {
      identityToken: `XBL3.0 x=${xsts.body.DisplayClaims.xui[0].uhs};${xsts.body.Token}`
    });
    if (login.status === 403) throw new AuthError('Mojang has not approved this launcher for logins yet');
    if (login.status === 429) throw new AuthError('Too many logins. Wait a minute and try again');
    if (login.status !== 200) throw new AuthError('Minecraft did not accept the login');
    const accessToken = login.body.access_token;
    const profile = await this.request(`${this.endpoints.minecraft}/minecraft/profile`, { headers: { Authorization: `Bearer ${accessToken}` } });
    if (profile.status === 404) throw new AuthError('This account does not own Minecraft: Java Edition');
    if (profile.status !== 200) throw new AuthError('Your Minecraft profile could not be loaded');
    return {
      name: profile.body.name,
      uuid: profile.body.id,
      accessToken,
      expiresAt: Date.now() + login.body.expires_in * 1000,
      refreshToken: tokens.refresh_token
    };
  }
}

module.exports = { Auth, AuthError };
