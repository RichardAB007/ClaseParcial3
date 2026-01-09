package com.miproyecto.brickbreaker;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Particula {
    
    private Circle circle;
    private double velocidadX;
    private double velocidadY;
    private double vida;           // Tiempo de vida restante
    private double vidaInicial;
    private double gravedad = 0.15;
    
    public Particula(double x, double y, Color color) {
        // Tamaño aleatorio pequeño
        double radio = 2 + Math.random() * 4;
        
        circle = new Circle(x, y, radio);
        circle.setFill(color);
        
        // Velocidad aleatoria en todas direcciones (explosión)
        double angulo = Math.random() * 2 * Math.PI;
        double velocidad = 2 + Math.random() * 5;
        velocidadX = Math.cos(angulo) * velocidad;
        velocidadY = Math.sin(angulo) * velocidad;
        
        // Vida aleatoria
        vida = 30 + Math.random() * 30;
        vidaInicial = vida;
    }
    
    // Actualizar física de la partícula
    public void actualizar() {
        // Mover
        circle.setCenterX(circle.getCenterX() + velocidadX);
        circle.setCenterY(circle.getCenterY() + velocidadY);
        
        // Aplicar gravedad
        velocidadY += gravedad;
        
        // Reducir vida
        vida--;
        
        // Desvanecer gradualmente
        double opacidad = vida / vidaInicial;
        circle.setOpacity(opacidad);
        
        // Reducir tamaño gradualmente
        double nuevoRadio = circle.getRadius() * 0.98;
        circle.setRadius(nuevoRadio);
    }
    
    // Verificar si la partícula sigue viva
    public boolean estaViva() {
        return vida > 0 && circle.getRadius() > 0.5;
    }
    
    public Circle getCircle() {
        return circle;
    }
}
