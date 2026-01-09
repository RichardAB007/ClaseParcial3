package com.miproyecto.brickbreaker;

import javafx.scene.paint.Color;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Circle;
import javafx.scene.effect.Glow;

public class Ball {
    
    public static final double RADIUS = 10;
    
    private Circle circle;
    private double velocidadX;
    private double velocidadY;
    private double velocidadBase = 5;
    
    // Nuevas propiedades para power-ups
    private boolean esFuego = false;
    private boolean tieneGravedad = false;
    private double gravedadFuerza = 0.05;
    
    public Ball(double x, double y) {
        crearVisual(x, y, false);
        velocidadX = velocidadBase;
        velocidadY = -velocidadBase;
    }
    
    // Constructor para multi-ball
    public Ball(double x, double y, double vx, double vy, boolean fuego) {
        crearVisual(x, y, fuego);
        this.velocidadX = vx;
        this.velocidadY = vy;
        this.esFuego = fuego;
    }
    
    private void crearVisual(double x, double y, boolean fuego) {
        Color colorPrincipal = fuego ? Color.ORANGE : Color.DEEPSKYBLUE;
        Color colorSecundario = fuego ? Color.RED : Color.DARKBLUE;
        
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.WHITE),
            new Stop(0.5, colorPrincipal),
            new Stop(1, colorSecundario)
        );
        
        circle = new Circle(x, y, RADIUS);
        circle.setFill(gradient);
        
        if (fuego) {
            Glow glow = new Glow(0.8);
            circle.setEffect(glow);
        }
    }
    
    public void mover() {
        // Aplicar gravedad si está activa
        if (tieneGravedad) {
            velocidadY += gravedadFuerza;
        }
        
        circle.setCenterX(circle.getCenterX() + velocidadX);
        circle.setCenterY(circle.getCenterY() + velocidadY);
    }
    
    public void rebotarHorizontal() {
        velocidadX = -velocidadX;
    }
    
    public void rebotarVertical() {
        velocidadY = -velocidadY;
    }
    
    public void rebotarConPaddle(Paddle paddle) {
        double paddleCentro = paddle.getX() + paddle.getWidth() / 2;
        double impacto = circle.getCenterX() - paddleCentro;
        double normalizado = impacto / (paddle.getWidth() / 2);
        
        velocidadX = normalizado * velocidadBase * 1.5;
        velocidadY = -Math.abs(velocidadY);
        
        if (Math.abs(velocidadX) > velocidadBase * 2) {
            velocidadX = Math.signum(velocidadX) * velocidadBase * 2;
        }
    }
    
    public void resetear(double x, double y) {
        circle.setCenterX(x);
        circle.setCenterY(y);
        velocidadX = velocidadBase;
        velocidadY = -velocidadBase;
        esFuego = false;
        tieneGravedad = false;
        
        // Restaurar visual normal
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.WHITE),
            new Stop(0.5, Color.DEEPSKYBLUE),
            new Stop(1, Color.DARKBLUE)
        );
        circle.setFill(gradient);
        circle.setEffect(null);
    }
    
    public void aumentarVelocidad() {
        double factor = 1.02;
        velocidadX *= factor;
        velocidadY *= factor;
    }
    
    // Activar modo fuego
    public void activarFuego() {
        esFuego = true;
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.YELLOW),
            new Stop(0.5, Color.ORANGE),
            new Stop(1, Color.RED)
        );
        circle.setFill(gradient);
        circle.setEffect(new Glow(0.8));
    }
    
    public void desactivarFuego() {
        esFuego = false;
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.WHITE),
            new Stop(0.5, Color.DEEPSKYBLUE),
            new Stop(1, Color.DARKBLUE)
        );
        circle.setFill(gradient);
        circle.setEffect(null);
    }
    
    // Activar gravedad
    public void activarGravedad() {
        tieneGravedad = true;
    }
    
    public void desactivarGravedad() {
        tieneGravedad = false;
    }
    
    // Getters
    public Circle getRectangle() { return circle; }
    public double getX() { return circle.getCenterX(); }
    public double getY() { return circle.getCenterY(); }
    public double getVelocidadX() { return velocidadX; }
    public double getVelocidadY() { return velocidadY; }
    public boolean esFuego() { return esFuego; }
    public boolean tieneGravedad() { return tieneGravedad; }
    
    public void setVelocidadY(double vy) { this.velocidadY = vy; }
    public void setVelocidadX(double vx) { this.velocidadX = vx; }
    
    // Calcular ángulo actual (para panel de física)
    public double getAngulo() {
        return Math.toDegrees(Math.atan2(velocidadY, velocidadX));
    }
    
    // Calcular velocidad total
    public double getVelocidadTotal() {
        return Math.sqrt(velocidadX * velocidadX + velocidadY * velocidadY);
    }
}