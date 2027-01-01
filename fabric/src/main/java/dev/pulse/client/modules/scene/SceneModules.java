package dev.pulse.client.modules.scene;

import dev.pulse.client.module.ModuleManager;

public final class SceneModules {
    private SceneModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new BlockOutline());
        modules.register(new HandPosition());
        modules.register(new TimeChanger());
        modules.register(new SkyColor());
        modules.register(new FovEffects());
        modules.register(new ViewBobbing());
        modules.register(new Halo());
        modules.register(new OwnNametag());
        modules.register(new NametagStyle());
        modules.register(new TntTimer());
        modules.register(new ChunkBorders());
        modules.register(new ItemSize());
        modules.register(new HideArmor());
        modules.register(new StuckArrows());
        modules.register(new EntityDistance());
        modules.register(new BeaconBeams());
        modules.register(new EntityShadows());
        modules.register(new HitParticles());
        modules.register(new StepParticles());
        modules.register(new ParticleAura());
        modules.register(new ItemLabels());
        modules.register(new Breadcrumbs());
        modules.register(new Ruler());
        modules.register(new LightOverlay());
        modules.register(new CircleGuide());
        modules.register(new BuildGrid());
        modules.register(new MirrorGuide());
        modules.register(new MotionTrail());
        modules.register(new LandingRing());
        modules.register(new AmbientParticles());
        modules.register(new LevelEffect());
    }
}
