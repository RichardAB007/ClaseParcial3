package com.miproyecto.brickbreaker;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.effect.Glow;

public class PowerUp {
    
    // Tipos de power-ups
    public enum Tipo {
        MULTI_BALL,      // Divide la pelota en 3
        PADDLE_GRANDE,   // Agranda el paddle
        BOLA_FUEGO,      // Atraviesa ladrillos
        ESCUDO,          // Barrera protectora
        VIDA_EXTRA,      // +1 vida
        GRAVEDAD         // Activa gravedad
    }
    
    private Circle circle;
    private Tipo tipo;
    private double velocidadCaida = 3;
    private boolean activo = true;
    
    // Colores según tipo
    private static final Color[] COLORES = {
        Color.CYAN,      // MULTI_BALL
        Color.LIME,      // PADDLE_GRANDE
        Color.ORANGERED, // BOLA_FUEGO
        Color.BLUE,      // ESCUDO
        Color.HOTPINK,   // VIDA_EXTRA
        Color.PURPLE     // GRAVEDAD
    };
    
    // Símbolos para identificar
    private static final String[] SIMBOLOS = {"⊕", "▬", "🔥", "▼", "♥", "↓"};
    
    public PowerUp(double x, double y, Tipo tipo) {
        this.tipo = tipo;
        
        circle = new Circle(x, y, 12);
        circle.setFill(COLORES[tipo.ordinal()]);
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(2);
        
        // Efecto de brillo
        Glow glow = new Glow(0.8);
        circle.setEffect(glow);
    }
    
    // Mover hacia abajo
    public void mover() {
        circle.setCenterY(circle.getCenterY() + velocidadCaida);
    }
    
    // Verificar si salió de la pantalla
    public boolean fueraDePantalla(double altura) {
        return circle.getCenterY() > altura;
    }
    
    // Verificar colisión con paddle
    public boolean colisionaConPaddle(Paddle paddle) {
        return circle.getBoundsInParent().intersects(
            paddle.getRectangle().getBoundsInParent()
        );
    }
    
    // Getters
    public Circle getCircle() { return circle; }
    public Tipo getTipo() { return tipo; }
    public boolean isActivo() { return activo; }
    public void desactivar() { activo = false; }
    
    public double getX() { return circle.getCenterX(); }
    public double getY() { return circle.getCenterY(); }
    
    // Obtener nombre del power-up
    public String getNombre() {
        switch (tipo) {
            case MULTI_BALL: return "Multi-Ball";
            case PADDLE_GRANDE: return "Paddle Grande";
            case BOLA_FUEGO: return "Bola de Fuego";
            case ESCUDO: return "Escudo";
            case VIDA_EXTRA: return "Vida Extra";
            case GRAVEDAD: return "Gravedad";
            default: return "";
        }
    }
}
