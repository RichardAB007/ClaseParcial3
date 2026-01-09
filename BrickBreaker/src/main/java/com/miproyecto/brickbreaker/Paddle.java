package com.miproyecto.brickbreaker;

import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Rectangle;

public class Paddle {
    
    private double width = 120;
    private double widthOriginal = 120;
    private double height = 15;
    private double velocidad = 12;
    
    private Rectangle rectangle;
    
    public Paddle(double x, double y) {
        crearVisual(x, y, false);
    }
    
    private void crearVisual(double x, double y, boolean grande) {
        Color color1 = grande ? Color.LIGHTGREEN : Color.LIGHTCYAN;
        Color color2 = grande ? Color.LIMEGREEN : Color.DEEPSKYBLUE;
        Color color3 = grande ? Color.DARKGREEN : Color.DARKBLUE;
        
        LinearGradient gradient = new LinearGradient(
            0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, color1),
            new Stop(0.5, color2),
            new Stop(1, color3)
        );
        
        if (rectangle == null) {
            rectangle = new Rectangle(x, y, width, height);
        }
        
        rectangle.setFill(gradient);
        rectangle.setArcWidth(20);
        rectangle.setArcHeight(20);
        rectangle.setStroke(Color.WHITE);
        rectangle.setStrokeWidth(2);
    }
    
    public void moverIzquierda() {
        double nuevaX = rectangle.getX() - velocidad;
        if (nuevaX >= 0) {
            rectangle.setX(nuevaX);
        } else {
            rectangle.setX(0);
        }
    }
    
    public void moverDerecha(double limiteX) {
        double nuevaX = rectangle.getX() + velocidad;
        if (nuevaX + width <= limiteX) {
            rectangle.setX(nuevaX);
        } else {
            rectangle.setX(limiteX - width);
        }
    }
    
    public boolean colisionaCon(Ball ball) {
        return rectangle.getBoundsInParent().intersects(
            ball.getRectangle().getBoundsInParent()
        );
    }
    
    public void resetear(double x) {
        width = widthOriginal;
        rectangle.setWidth(width);
        rectangle.setX(x - width / 2);
        crearVisual(rectangle.getX(), rectangle.getY(), false);
    }
    
    // Agrandar paddle (power-up)
    public void agrandar() {
        double centro = rectangle.getX() + width / 2;
        width = widthOriginal * 1.5;
        rectangle.setWidth(width);
        rectangle.setX(centro - width / 2);
        crearVisual(rectangle.getX(), rectangle.getY(), true);
    }
    
    // Restaurar tamaño original
    public void restaurarTamanio() {
        double centro = rectangle.getX() + width / 2;
        width = widthOriginal;
        rectangle.setWidth(width);
        rectangle.setX(centro - width / 2);
        crearVisual(rectangle.getX(), rectangle.getY(), false);
    }
    
    // Getters
    public Rectangle getRectangle() { return rectangle; }
    public double getX() { return rectangle.getX(); }
    public double getY() { return rectangle.getY(); }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
}