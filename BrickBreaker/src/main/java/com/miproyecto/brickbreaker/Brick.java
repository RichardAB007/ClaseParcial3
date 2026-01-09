package com.miproyecto.brickbreaker;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Brick {
    
    // Dimensiones del ladrillo
    public static final double WIDTH = 70;
    public static final double HEIGHT = 25;
    
    // El rectángulo visual
    private Rectangle rectangle;
    
    // Estado del ladrillo
    private boolean destruido;
    
    // Puntos que da al destruirse
    private int puntos;
    
    // Resistencia (golpes necesarios para destruir)
    private int resistencia;
    
    // Constructor
    public Brick(double x, double y, Color color, int resistencia) {
        this.destruido = false;
        this.resistencia = resistencia;
        this.puntos = resistencia * 10;
        
        // Crear el rectángulo visual
        rectangle = new Rectangle(x, y, WIDTH, HEIGHT);
        rectangle.setFill(color);
        rectangle.setStroke(Color.WHITE);
        rectangle.setStrokeWidth(2);
        rectangle.setArcWidth(8);
        rectangle.setArcHeight(8);
    }
    
    // Método para recibir golpe
    public boolean recibirGolpe() {
        resistencia--;
        
        if (resistencia <= 0) {
            destruido = true;
            rectangle.setVisible(false);
            return true; // Fue destruido
        }
        
        // Cambiar color según resistencia
        actualizarColor();
        return false;
    }
    
    // Actualizar color según resistencia restante
    private void actualizarColor() {
        switch (resistencia) {
            case 3:
                rectangle.setFill(Color.ORANGE);
                break;
            case 2:
                rectangle.setFill(Color.YELLOW);
                break;
            case 1:
                rectangle.setFill(Color.LIGHTGREEN);
                break;
        }
    }
    
    // Verificar colisión con la pelota
    public boolean colisionaCon(Ball ball) {
        if (destruido) return false;
        
        return rectangle.getBoundsInParent().intersects(
            ball.getRectangle().getBoundsInParent()
        );
    }
    
    // Getters
    public Rectangle getRectangle() {
        return rectangle;
    }
    
    public boolean isDestruido() {
        return destruido;
    }
    
    public int getPuntos() {
        return puntos;
    }
    
    public double getX() {
        return rectangle.getX();
    }
    
    public double getY() {
        return rectangle.getY();
    }
}
