# Task D: Social, privacy and chat

**Objective.** Implement in `modules/social` and `modules/chat`:
1. `stream_mode` (category UTILITY) installs a `Privacy.Policy` while enabled. Settings: own name (with alias), other players' names, server address, coordinates, chat, notifications, music. Names must also be replaced where vanilla draws them (name tags, tab list, chat, scoreboard), via a cheap text replacement with a cache that costs nothing while disabled. Free text also masks IPs and known server addresses.
2. `friends` always-available local list in `friends.json` (name, note, category, favourite) and page "Friends": add, remove, search, edit, filter; shows "On this server" when the tab list contains the friend, otherwise "Not on this server" and never "online/offline". State on the page that cross-server status would need an online service. Expose a small `FriendsStore` API.
3. `friend_notifications` toast when a friend joins or leaves the current server's tab list; no burst on joining a server.
4. `chat_tabs` tabs above the chat input: All, Players, System, Direct plus user-defined text/regex filters (reject invalid or very long regex). 5. `chat_timestamps` format 12/24 h, seconds, colour. 6. `chat_search` filters visible history from a field in the chat screen. 7. `chat_copy` right click copies a line, button exports the history to a file the user is told about. 8. `chat_style` opacity, width/scale, text shadow, background, longer history (up to 1000), no clearing on disconnect.
9. `scoreboard_style` hide score numbers, background, opacity, scale, position, hide completely. 10. `tab_list` numeric ping, highlight friends, player count header, max columns. 11. `bars` boss bar and action bar visibility, offset and scale.

**Dependencies.** Core framework only.
**May modify.** `modules/social/**`, `modules/chat/**`, `mixin/social/**`, `mixin/chat/**`, `mixins.pulse.social.json`, `mixins.pulse.chat.json`, matching test directories.
**Must not modify.** Everything else.
**Interfaces.** `Privacy`, `Notifications`, `Session`, `MenuPage`, `Ui`, `JsonFiles`.
**Acceptance.** The five chat modules work alone and all together; vanilla behaviour returns exactly when disabled; chat click and hover events keep working.
**Tests.** Masking, friend store, chat filters, timestamp formatting, join/leave diffing.
