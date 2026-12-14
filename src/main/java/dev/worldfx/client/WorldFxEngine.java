package dev.worldfx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Local-only visual simulation. It never sends packets or contacts external services. */
public final class WorldFxEngine {
    private static final Identifier GLOW = Identifier.of("worldfx", "textures/particles/glow.png");
    private static final Random RANDOM = new Random();
    private static final int MAX_PARTICLES = 4096;

    private final List<FxParticle> effectParticles = new ArrayList<>();
    private final List<FxParticle> worldParticles = new ArrayList<>();
    private final List<FxParticle> moduleWorldParticles = new ArrayList<>();
    private Vec3d lastPlayerPos;
    private int tick;
    private int shootingSpawnTimer;
    private String lastWorldMode = "";

    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            clearAll();
            lastPlayerPos = null;
            return;
        }
        tick++;
        Vec3d playerPos = client.player.getPos();

        if (!WorldFxSettings.particlesEnabled) {
            effectParticles.clear();
            worldParticles.clear();
        } else {
            if (WorldFxSettings.onMovement && lastPlayerPos != null && playerPos.squaredDistanceTo(lastPlayerPos) > 0.0004) {
                spawn(effectParticles, playerPos.add(rand(-0.15, 0.15), rand(0.1, client.player.getHeight()), rand(-0.15, 0.15)),
                    new Vec3d(rand(-0.3, 0.3), rand(-0.03, 0.3), rand(-0.3, 0.3)), 52, selectedType(), baseSize(), 1.0f);
            }

            if (WorldFxSettings.projectileTrails && tick % 2 == 0) {
                for (Entity entity : client.world.getEntities()) {
                    if (!(entity instanceof PersistentProjectileEntity) && !(entity instanceof EnderPearlEntity)) continue;
                    if (entity.isRemoved() || entity.getVelocity().lengthSquared() < 0.0002) continue;
                    for (int i = 0; i < WorldFxSettings.trailCount; i++) {
                        spawn(effectParticles,
                            entity.getPos().add(rand(-0.08, 0.08), rand(-0.08, 0.08), rand(-0.08, 0.08)),
                            new Vec3d(rand(-0.15, 0.15), rand(-0.15, 0.15), rand(-0.15, 0.15)),
                            48, selectedType(), baseSize(), 0.85f);
                    }
                }
            }

            if (WorldFxSettings.worldParticles && tick % 10 == 0) {
                for (int i = 0; i < WorldFxSettings.worldCount; i++) {
                    double x = playerPos.x + rand(-24, 24);
                    double z = playerPos.z + rand(-24, 24);
                    BlockPos top = client.world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(x, playerPos.y, z));
                    Vec3d pos = new Vec3d(top.getX() + rand(-3, 3), playerPos.y + rand(client.player.getHeight(), 24), top.getZ() + rand(-3, 3));
                    while (!client.world.isAir(BlockPos.ofFloored(pos)) && pos.y < client.world.getTopYInclusive()) pos = pos.add(0, 1, 0);
                    spawn(worldParticles, pos,
                        new Vec3d(client.player.getVelocity().x + rand(-0.6, 0.6), rand(-0.01, 0.44), client.player.getVelocity().z + rand(-0.6, 0.6)),
                        70, selectedType(), baseSize(), 0.9f);
                }
            }
        }

        if (!WorldFxSettings.worldEnabled) {
            moduleWorldParticles.clear();
            lastWorldMode = WorldFxSettings.worldMode;
        } else {
            if (!WorldFxSettings.worldMode.equals(lastWorldMode)) {
                moduleWorldParticles.clear();
                shootingSpawnTimer = 0;
                lastWorldMode = WorldFxSettings.worldMode;
            }
            if ("Classic".equals(WorldFxSettings.worldMode)) {
                shootingSpawnTimer = 0;
                while (moduleWorldParticles.size() > WorldFxSettings.starCount) moduleWorldParticles.remove(0);
                if (tick % 4 == 0 && moduleWorldParticles.size() < WorldFxSettings.starCount) {
                    int missing = WorldFxSettings.starCount - moduleWorldParticles.size();
                    for (int i = 0; i < Math.min(4, missing); i++) {
                        Vec3d pos = playerPos.add(rand(-18, 18), rand(2.0, 7.0), rand(-18, 18));
                        Vec3d velocity = new Vec3d(rand(-0.01, 0.01), rand(-0.008, 0.008), rand(-0.01, 0.01));
                        String sprite = "Round".equals(WorldFxSettings.starShape) ? "circle" : "client";
                        spawn(moduleWorldParticles, pos, velocity, 140, sprite, WorldFxSettings.starSize / 100.0f * 0.16f, 0.8f);
                    }
                }
            } else if ("Shooting Stars".equals(WorldFxSettings.worldMode)) {
                if (shootingSpawnTimer-- <= 0) {
                    int count = Math.max(1, WorldFxSettings.starCount / 6);
                    for (int i = 0; i < count; i++) {
                        Vec3d pos = playerPos.add(rand(-28, 28), rand(12, 30), rand(-28, 28));
                        double speed = WorldFxSettings.starSpeed / 100.0 * 15.0 + 2.0;
                        Vec3d velocity = new Vec3d(speed * rand(-1.1, -0.5), speed * rand(-0.2, 0.2), speed * rand(-0.4, 0.4));
                        float length = WorldFxSettings.starLength / 100.0f;
                        spawn(moduleWorldParticles, pos, velocity, 42, "star", WorldFxSettings.starSize / 100.0f * 0.30f, length);
                    }
                    shootingSpawnTimer = Math.max(2, 13 - WorldFxSettings.starSpeed / 25);
                }
            } else if ("Fireflies".equals(WorldFxSettings.worldMode)) {
                shootingSpawnTimer = 0;
                while (moduleWorldParticles.size() > WorldFxSettings.starCount) moduleWorldParticles.remove(0);
                if (tick % 3 == 0 && moduleWorldParticles.size() < WorldFxSettings.starCount) {
                    int missing = WorldFxSettings.starCount - moduleWorldParticles.size();
                    for (int i = 0; i < Math.min(3, missing); i++) {
                        Vec3d pos = playerPos.add(rand(-14, 14), rand(0.5, 5.5), rand(-14, 14));
                        Vec3d velocity = new Vec3d(rand(-0.018, 0.018), rand(-0.012, 0.018), rand(-0.018, 0.018));
                        FxParticle firefly = createParticle(pos, velocity, 220, "glow",
                            WorldFxSettings.starSize / 100.0f * 0.20f, 0.7f);
                        int base = WorldFxSettings.color();
                        float tint = (float) rand(0.72, 1.0);
                        firefly.totemColor = true;
                        firefly.red = Math.min(255, (int) (((base >> 16) & 255) * tint + 24));
                        firefly.green = Math.min(255, (int) (((base >> 8) & 255) * tint + 30));
                        firefly.blue = Math.min(255, (int) ((base & 255) * tint + 12));
                        addParticle(moduleWorldParticles, firefly);
                    }
                }
            }
        }

        update(effectParticles, client);
        update(worldParticles, client);
        update(moduleWorldParticles, client);
        lastPlayerPos = playerPos;
    }

    public void onAttack(Entity target) {
        if (!WorldFxSettings.particlesEnabled || !WorldFxSettings.onAttack || target == null) return;
        for (int i = 0; i < WorldFxSettings.attackCount; i++) {
            spawn(effectParticles,
                new Vec3d(target.getX() + rand(-0.18, 0.18), target.getY() + rand(0.1, target.getHeight()), target.getZ() + rand(-0.18, 0.18)),
                new Vec3d(rand(-1.0, 1.0), rand(-1.0, 0.5), rand(-1.0, 1.0)),
                52, selectedType(), baseSize(), 1.0f);
        }
    }

    public void onTotem(Entity target) {
        if (!WorldFxSettings.particlesEnabled || !WorldFxSettings.onTotem || target == null) return;
        int[][] palette = {{221, 218, 127}, {127, 221, 144}, {255, 215, 0}, {50, 205, 50}};
        for (int i = 0; i < WorldFxSettings.totemCount; i++) {
            double angle = rand(0, Math.PI * 2);
            double speed = rand(0.25, 0.4);
            FxParticle particle = createParticle(
                new Vec3d(target.getX() + rand(-0.2, 0.2), target.getY() + rand(0.1, target.getHeight()), target.getZ() + rand(-0.2, 0.2)),
                new Vec3d(Math.cos(angle) * speed, rand(0.0, target.getHeight() / 4.0), Math.sin(angle) * speed),
                70, selectedType(), baseSize(), 1.0f);
            int[] color = palette[RANDOM.nextInt(palette.length)];
            particle.totemColor = true;
            particle.red = color[0]; particle.green = color[1]; particle.blue = color[2];
            addParticle(effectParticles, particle);
        }
    }

    public void render(WorldRenderContext context) {
        if (context.matrixStack() == null) return;
        Camera camera = context.camera();
        MatrixStack matrices = context.matrixStack();
        Vec3d cam = camera.getPos();
        VertexConsumerProvider renderConsumers = context.consumers();
        if (renderConsumers == null) return;
        if (WorldFxSettings.worldEnabled || WorldFxSettings.particlesEnabled) {
            if (WorldFxSettings.worldEnabled) drawParticles(moduleWorldParticles, matrices, camera, cam, true, renderConsumers);
            if (WorldFxSettings.particlesEnabled) {
                drawParticles(worldParticles, matrices, camera, cam, false, renderConsumers);
                drawParticles(effectParticles, matrices, camera, cam, false, renderConsumers);
            }
            if (renderConsumers instanceof VertexConsumerProvider.Immediate immediate) immediate.draw();
        }
    }

    private void drawParticles(List<FxParticle> list, MatrixStack matrices, Camera camera, Vec3d cam, boolean worldMode, VertexConsumerProvider renderConsumers) {
        int baseColor = WorldFxSettings.color();
        int cr = (baseColor >> 16) & 255;
        int cg = (baseColor >> 8) & 255;
        int cb = baseColor & 255;
        for (FxParticle p : list) {
            float life = MathHelper.clamp(1.0f - (float) p.age / p.maxAge, 0.0f, 1.0f);
            float fadeIn = Math.min(1.0f, p.age / 8.0f);
            int alpha = MathHelper.clamp((int) (life * fadeIn * 230 * p.opacity), 0, 255);
            if (alpha <= 1) continue;
            int cycleColor = hsvToRgb(((System.currentTimeMillis() / 24L + p.seed * 7L) % 360L) / 360.0f, 0.78f, 1.0f);
            int r = p.totemColor ? p.red : (worldMode ? cr : (cycleColor >> 16) & 255);
            int g = p.totemColor ? p.green : (worldMode ? cg : (cycleColor >> 8) & 255);
            int b = p.totemColor ? p.blue : (worldMode ? cb : cycleColor & 255);
            float size = p.size;
            if (worldMode && "Shooting Stars".equals(WorldFxSettings.worldMode)) {
                size *= Math.max(0.2f, WorldFxSettings.starLength / 60.0f);
            }
            if (!worldMode && WorldFxSettings.glow && WorldFxSettings.glowStrength > 0.001) {
                int glowAlpha = MathHelper.clamp((int) (alpha * WorldFxSettings.glowStrength * 0.45), 0, 180);
                drawQuad(p, matrices, camera, cam, renderConsumers, r, g, b, glowAlpha, size * 2.8f, true);
            } else if (worldMode && WorldFxSettings.lighting) {
                int glowAlpha = MathHelper.clamp((int) (alpha * (WorldFxSettings.lightStrength / 150.0f) * 0.35f), 0, 140);
                float radiusScale = (float) (WorldFxSettings.lightRadius / 4.0);
                drawQuad(p, matrices, camera, cam, renderConsumers, r, g, b, glowAlpha, size * (2.0f + radiusScale), true);
            }
            drawQuad(p, matrices, camera, cam, renderConsumers, r, g, b, alpha, size, false);
        }
    }

    private void drawQuad(FxParticle p, MatrixStack matrices, Camera camera, Vec3d cam, VertexConsumerProvider renderConsumers,
                          int r, int g, int b, int alpha, float size, boolean glow) {
        matrices.push();
        matrices.translate(p.pos.x - cam.x, p.pos.y - cam.y, p.pos.z - cam.z);
        matrices.multiply(camera.getRotation());
        if (WorldFxSettings.rotation && !glow) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(p.rotation));
        }
        float sx = size;
        float sy = size;
        if (WorldFxSettings.worldEnabled && "Shooting Stars".equals(WorldFxSettings.worldMode) && p.stretch > 1) {
            sx *= p.stretch;
        }
        matrices.scale(-sx, sy, 1.0f);
        Identifier texture = glow ? GLOW : sprite(p.sprite);
        VertexConsumer buffer = renderConsumers.getBuffer(RenderLayer.getEntityTranslucent(texture));
        var matrix = matrices.peek().getPositionMatrix();
        put(buffer, matrix, -0.5f, -0.5f, r, g, b, alpha, 0, 1);
        put(buffer, matrix, 0.5f, -0.5f, r, g, b, alpha, 1, 1);
        put(buffer, matrix, 0.5f, 0.5f, r, g, b, alpha, 1, 0);
        put(buffer, matrix, -0.5f, 0.5f, r, g, b, alpha, 0, 0);
        matrices.pop();
    }

    private static void put(VertexConsumer buffer, org.joml.Matrix4f matrix,
                            float x, float y, int r, int g, int b, int a, float u, float v) {
        buffer.vertex(matrix, x, y, 0).color(r, g, b, a).texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0)
            .normal(0, 0, 1);
    }

    private static Identifier sprite(String key) {
        return Identifier.of("worldfx", "textures/particles/" + key + ".png");
    }

    private static void spawn(List<FxParticle> list, Vec3d pos, Vec3d velocity, int life, String sprite, float size, float stretch) {
        addParticle(list, createParticle(pos, velocity, life, sprite, size, stretch));
    }

    private static FxParticle createParticle(Vec3d pos, Vec3d velocity, int life, String sprite, float size, float stretch) {
        return new FxParticle(pos, velocity.multiply(0.05), life, sprite, size, (float) rand(0, 360), stretch, RANDOM.nextInt(10_000));
    }

    private static void addParticle(List<FxParticle> list, FxParticle particle) {
        if (list.size() >= MAX_PARTICLES) list.remove(0);
        list.add(particle);
    }

    private static String selectedType() {
        return switch (WorldFxSettings.particleType) {
            case "Circle" -> "circle";
            case "Bloom" -> "glow";
            case "Star" -> "star";
            case "Heart" -> "heart";
            case "Snow" -> "snowflake";
            case "Dollar" -> "dollar";
            case "Pumpkin" -> "pumpkin";
            default -> "client";
        };
    }

    private static float baseSize() {
        return 0.05f + (float) WorldFxSettings.particleSize * 0.2f;
    }

    private void update(List<FxParticle> list, MinecraftClient client) {
        Iterator<FxParticle> iterator = list.iterator();
        while (iterator.hasNext()) {
            FxParticle p = iterator.next();
            p.age++;
            if (p.age >= p.maxAge) {
                iterator.remove();
                continue;
            }
            Vec3d next = p.pos.add(p.velocity);
            BlockPos block = BlockPos.ofFloored(next);
            if (client.world != null && client.world.getBlockState(block).isFullCube(client.world, block)) {
                p.velocity = new Vec3d(-p.velocity.x * 0.72, Math.abs(p.velocity.y) * 0.55, -p.velocity.z * 0.72);
            } else {
                p.pos = next;
            }
            p.velocity = p.velocity.add(0, -0.0008, 0);
            p.rotation += 3.0f;
        }
    }

    private void clearAll() {
        effectParticles.clear();
        worldParticles.clear();
        moduleWorldParticles.clear();
    }


    private static int hsvToRgb(float hue, float saturation, float value) {
        float h = (hue - (float)Math.floor(hue)) * 6.0f;
        int sector = (int)Math.floor(h);
        float f = h - sector;
        float p = value * (1.0f - saturation);
        float q = value * (1.0f - saturation * f);
        float t = value * (1.0f - saturation * (1.0f - f));
        float r, g, b;
        switch (sector % 6) {
            case 0 -> { r = value; g = t; b = p; }
            case 1 -> { r = q; g = value; b = p; }
            case 2 -> { r = p; g = value; b = t; }
            case 3 -> { r = p; g = q; b = value; }
            case 4 -> { r = t; g = p; b = value; }
            default -> { r = value; g = p; b = q; }
        }
        return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    private static double rand(double min, double max) {
        return min + RANDOM.nextDouble() * (max - min);
    }

    private static final class FxParticle {
        Vec3d pos;
        Vec3d velocity;
        final int maxAge;
        final String sprite;
        final float size;
        final float stretch;
        final int seed;
        float rotation;
        int age;
        float opacity;
        boolean totemColor;
        int red, green, blue;

        FxParticle(Vec3d pos, Vec3d velocity, int maxAge, String sprite, float size, float rotation, float stretch, int seed) {
            this.pos = pos;
            this.velocity = velocity;
            this.maxAge = maxAge;
            this.sprite = sprite;
            this.size = size;
            this.rotation = rotation;
            this.stretch = stretch;
            this.seed = seed;
            this.opacity = 1.0f;
        }
    }
}
