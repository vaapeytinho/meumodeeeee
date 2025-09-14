package com.yourname.combatfix.utils;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class MathUtils {

    /**
     * Interpola linearmente entre dois valores
     */
    public static double lerp(double start, double end, double progress) {
        return start + (end - start) * progress;
    }

    /**
     * Interpola entre duas posições 3D
     */
    public static Vec3 lerpVec3(Vec3 start, Vec3 end, double progress) {
        return Vec3.createVectorHelper(
                lerp(start.xCoord, end.xCoord, progress),
                lerp(start.yCoord, end.yCoord, progress),
                lerp(start.zCoord, end.zCoord, progress)
        );
    }

    /**
     * Clamp um valor entre min e max
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Clamp um valor float
     */
    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Clamp um valor int
     */
    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Calcula distância 2D (sem Y)
     */
    public static double distance2D(double x1, double z1, double x2, double z2) {
        double dx = x2 - x1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dz * dz);
    }

    /**
     * Calcula distância 3D
     */
    public static double distance3D(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Normaliza um ângulo para estar entre -180 e 180
     */
    public static float normalizeAngle(float angle) {
        return MathHelper.wrapAngleTo180_float(angle);
    }

    /**
     * Calcula a diferença angular entre dois ângulos
     */
    public static float angleDifference(float angle1, float angle2) {
        return normalizeAngle(angle2 - angle1);
    }

    /**
     * Converte graus para radianos
     */
    public static double toRadians(double degrees) {
        return degrees * Math.PI / 180.0;
    }

    /**
     * Converte radianos para graus
     */
    public static double toDegrees(double radians) {
        return radians * 180.0 / Math.PI;
    }

    /**
     * Smooth step function para interpolação suave
     */
    public static double smoothStep(double edge0, double edge1, double x) {
        double t = clamp((x - edge0) / (edge1 - edge0), 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Calcula o produto escalar entre dois vetores 3D
     */
    public static double dotProduct(Vec3 a, Vec3 b) {
        return a.xCoord * b.xCoord + a.yCoord * b.yCoord + a.zCoord * b.zCoord;
    }

    /**
     * Normaliza um vetor 3D
     */
    public static Vec3 normalize(Vec3 vec) {
        double length = Math.sqrt(vec.xCoord * vec.xCoord + vec.yCoord * vec.yCoord + vec.zCoord * vec.zCoord);
        if (length == 0) return Vec3.createVectorHelper(0, 0, 0);

        return Vec3.createVectorHelper(
                vec.xCoord / length,
                vec.yCoord / length,
                vec.zCoord / length
        );
    }

    /**
     * Calcula o comprimento de um vetor 3D
     */
    public static double vectorLength(Vec3 vec) {
        return Math.sqrt(vec.xCoord * vec.xCoord + vec.yCoord * vec.yCoord + vec.zCoord * vec.zCoord);
    }

    /**
     * Função para verificar se um número está próximo de outro (epsilon comparison)
     */
    public static boolean isNearlyEqual(double a, double b, double epsilon) {
        return Math.abs(a - b) < epsilon;
    }

    /**
     * Função para verificar se um float está próximo de outro
     */
    public static boolean isNearlyEqual(float a, float b, float epsilon) {
        return Math.abs(a - b) < epsilon;
    }
}