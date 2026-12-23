package dev.calyren.echoes_of_the_deep.client.particle;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class EchoParticle extends TextureSheetParticle {
    private static final int LIFETIME = 100;
    private static final int FADE_TICKS = 20;
    private static final int FULL_BRIGHT = 0xF000F0;

    private int delay;

    protected EchoParticle(ClientLevel level, double x, double y, double z, int delay, SpriteSet sprites) {
        super(level, x, y, z);
        this.delay = delay;
        this.quadSize = 4.0F;
        this.gravity = 0.0F;
        this.lifetime = LIFETIME;
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.delay > 0) {
            this.delay--;
            return;
        }
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        int growTicks = this.lifetime - FADE_TICKS;
        if (this.age <= growTicks) {
            this.quadSize = 4.0F + (float) this.age / (float) growTicks * 4.0F;
        } else {
            this.alpha = 1.0F - (float) (this.age - growTicks) / (float) FADE_TICKS;
            this.quadSize = 8.0F;
        }
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTick) {
        if (this.delay > 0) return;

        Vec3 cam = camera.getPosition();
        float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - cam.x());
        float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - cam.y());
        float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - cam.z());
        float s = this.getQuadSize(partialTick);

        float u0 = this.getU0(), u1 = this.getU1(), v0 = this.getV0(), v1 = this.getV1();

        vertex(consumer, px - s, py, pz - s, u1, v1);
        vertex(consumer, px - s, py, pz + s, u1, v0);
        vertex(consumer, px + s, py, pz + s, u0, v0);
        vertex(consumer, px + s, py, pz - s, u0, v1);

        vertex(consumer, px + s, py, pz - s, u0, v1);
        vertex(consumer, px + s, py, pz + s, u0, v0);
        vertex(consumer, px - s, py, pz + s, u1, v0);
        vertex(consumer, px - s, py, pz - s, u1, v1);
    }

    private void vertex(VertexConsumer consumer, float x, float y, float z, float u, float v) {
        consumer.addVertex(x, y, z)
                .setUv(u, v)
                .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
                .setLight(FULL_BRIGHT);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new EchoParticle(level, x, y + 0.5, z, 2, this.sprites);
        }
    }
}
