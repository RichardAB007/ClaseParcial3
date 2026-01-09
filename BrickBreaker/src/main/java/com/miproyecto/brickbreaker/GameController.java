package com.miproyecto.brickbreaker;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class GameController {
    
    private Pane root;
    private Scene scene;
    
    // Elementos del juego
    private ArrayList<Ball> balls;
    private Paddle paddle;
    private ArrayList<Brick> bricks;
    private ArrayList<PowerUp> powerUps;
    private ArrayList<Particula> particulas;
    
    // Escudo
    private Rectangle escudo;
    private boolean escudoActivo = false;
    
    // Estado del juego
    private int puntuacion;
    private int vidas;
    private int nivel;
    private boolean juegoActivo;
    private boolean juegoPausado;
    
    // Contadores de power-ups activos
    private int tiempoPaddleGrande = 0;
    private int tiempoFuego = 0;
    private int tiempoGravedad = 0;
    private int tiempoEscudo = 0;
    
    // Labels de informacion
    private Label labelPuntuacion;
    private Label labelVidas;
    private Label labelNivel;
    private Label labelMensaje;
    private Label labelPowerUp;
    
    // Panel de fisica
    private Label labelFisicaTitulo;
    private Label labelVelocidad;
    private Label labelAngulo;
    private Label labelPelotas;
    private Label labelColisiones;
    private int contadorColisiones = 0;
    
    // Teclas
    private Set<KeyCode> teclasPresionadas;
    
    // Loop del juego
    private AnimationTimer gameLoop;
    
    public GameController(Pane root, Scene scene) {
        this.root = root;
        this.scene = scene;
        this.balls = new ArrayList<>();
        this.bricks = new ArrayList<>();
        this.powerUps = new ArrayList<>();
        this.particulas = new ArrayList<>();
        this.teclasPresionadas = new HashSet<>();
        this.puntuacion = 0;
        this.vidas = 3;
        this.nivel = 1;
        this.juegoActivo = false;
        this.juegoPausado = false;
        
        configurarUI();
        configurarPanelFisica();
        configurarTeclas();
    }
    
    private void configurarUI() {
        String estiloLabel = "-fx-text-fill: white;";
        Font fuente = Font.font("Arial", FontWeight.BOLD, 16);
        
        labelPuntuacion = new Label("Puntuacion: 0");
        labelPuntuacion.setFont(fuente);
        labelPuntuacion.setStyle(estiloLabel);
        labelPuntuacion.setLayoutX(200);
        labelPuntuacion.setLayoutY(App.HEIGHT - 40);
        
        labelVidas = new Label("Vidas: ♥♥♥");
        labelVidas.setFont(fuente);
        labelVidas.setStyle(estiloLabel);
        labelVidas.setLayoutX(App.WIDTH / 2 - 30);
        labelVidas.setLayoutY(App.HEIGHT - 40);
        
        labelNivel = new Label("Nivel: 1");
        labelNivel.setFont(fuente);
        labelNivel.setStyle(estiloLabel);
        labelNivel.setLayoutX(App.WIDTH - 100);
        labelNivel.setLayoutY(App.HEIGHT - 40);
        
        labelMensaje = new Label("Presiona ESPACIO para comenzar");
        labelMensaje.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        labelMensaje.setStyle("-fx-text-fill: #FFD700;");
        labelMensaje.setLayoutX(App.WIDTH / 2 - 180);
        labelMensaje.setLayoutY(App.HEIGHT / 2);
        
        labelPowerUp = new Label("");
        labelPowerUp.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        labelPowerUp.setStyle("-fx-text-fill: #00FF00;");
        labelPowerUp.setLayoutX(200);
        labelPowerUp.setLayoutY(App.HEIGHT - 60);
        
        root.getChildren().addAll(labelPuntuacion, labelVidas, labelNivel, 
                                   labelMensaje, labelPowerUp);
    }
    
    private void configurarPanelFisica() {
        // Panel en la esquina inferior izquierda
        Rectangle panelFondo = new Rectangle(10, App.HEIGHT - 145, 180, 100);
        panelFondo.setFill(Color.rgb(0, 0, 0, 0.8));
        panelFondo.setStroke(Color.CYAN);
        panelFondo.setStrokeWidth(2);
        panelFondo.setArcWidth(10);
        panelFondo.setArcHeight(10);
        
        Font fuentePanel = Font.font("Courier New", FontWeight.BOLD, 11);
        String estilo = "-fx-text-fill: #00FFFF;";
        
        double baseY = App.HEIGHT - 140;
        
        labelFisicaTitulo = new Label("[ PANEL FISICA ]");
        labelFisicaTitulo.setFont(Font.font("Courier New", FontWeight.BOLD, 12));
        labelFisicaTitulo.setStyle("-fx-text-fill: #FFD700;");
        labelFisicaTitulo.setLayoutX(20);
        labelFisicaTitulo.setLayoutY(baseY);
        
        labelVelocidad = new Label("Velocidad: 0.00");
        labelVelocidad.setFont(fuentePanel);
        labelVelocidad.setStyle(estilo);
        labelVelocidad.setLayoutX(20);
        labelVelocidad.setLayoutY(baseY + 18);
        
        labelAngulo = new Label("Angulo: 0.0 grados");
        labelAngulo.setFont(fuentePanel);
        labelAngulo.setStyle(estilo);
        labelAngulo.setLayoutX(20);
        labelAngulo.setLayoutY(baseY + 36);
        
        labelPelotas = new Label("Pelotas: 1");
        labelPelotas.setFont(fuentePanel);
        labelPelotas.setStyle(estilo);
        labelPelotas.setLayoutX(20);
        labelPelotas.setLayoutY(baseY + 54);
        
        labelColisiones = new Label("Colisiones: 0");
        labelColisiones.setFont(fuentePanel);
        labelColisiones.setStyle(estilo);
        labelColisiones.setLayoutX(20);
        labelColisiones.setLayoutY(baseY + 72);
        
        root.getChildren().addAll(panelFondo, labelFisicaTitulo, labelVelocidad, 
                                   labelAngulo, labelPelotas, labelColisiones);
    }
    
    private void configurarTeclas() {
        scene.setOnKeyPressed(e -> {
            teclasPresionadas.add(e.getCode());
            
            if (e.getCode() == KeyCode.SPACE) {
                if (!juegoActivo) {
                    comenzarJuego();
                } else {
                    juegoPausado = !juegoPausado;
                    labelMensaje.setVisible(juegoPausado);
                    if (juegoPausado) {
                        labelMensaje.setText("PAUSADO - Presiona ESPACIO");
                    }
                }
            }
            
            if (e.getCode() == KeyCode.R) {
                reiniciarJuego();
            }
        });
        
        scene.setOnKeyReleased(e -> teclasPresionadas.remove(e.getCode()));
    }
    
    public void iniciarJuego() {
        crearPaddle();
        crearBall();
        crearBricks();
        crearGameLoop();
    }
    
    private void crearPaddle() {
        double paddleX = App.WIDTH / 2 - 60;
        double paddleY = App.HEIGHT - 80;
        paddle = new Paddle(paddleX, paddleY);
        root.getChildren().add(paddle.getRectangle());
    }
    
    private void crearBall() {
        balls.clear();
        Ball ball = new Ball(App.WIDTH / 2, App.HEIGHT - 100);
        balls.add(ball);
        root.getChildren().add(ball.getRectangle());
    }
    
    private void crearBricks() {
        for (Brick brick : bricks) {
            root.getChildren().remove(brick.getRectangle());
        }
        bricks.clear();
        
        Color[] colores = {
            Color.rgb(255, 82, 82),
            Color.rgb(255, 159, 67),
            Color.rgb(254, 211, 48),
            Color.rgb(38, 222, 129),
            Color.rgb(69, 170, 242)
        };
        
        int[] resistencias = {4, 3, 2, 1, 1};
        int filas = Math.min(5, 3 + nivel);
        int columnas = 10;
        
        double inicioX = 35;
        double inicioY = 60;
        double espacioX = 5;
        double espacioY = 5;
        
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < columnas; col++) {
                double x = inicioX + col * (Brick.WIDTH + espacioX);
                double y = inicioY + fila * (Brick.HEIGHT + espacioY);
                
                int resistencia = resistencias[fila % resistencias.length];
                if (nivel > 1) {
                    resistencia = Math.min(4, resistencia + (nivel - 1) / 2);
                }
                
                Brick brick = new Brick(x, y, colores[fila % colores.length], resistencia);
                bricks.add(brick);
                root.getChildren().add(brick.getRectangle());
            }
        }
    }
    
    private void crearGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (juegoActivo && !juegoPausado) {
                    actualizar();
                }
            }
        };
        gameLoop.start();
    }
    
    private void comenzarJuego() {
        juegoActivo = true;
        labelMensaje.setVisible(false);
    }
    
    private void actualizar() {
        if (teclasPresionadas.contains(KeyCode.LEFT) || 
            teclasPresionadas.contains(KeyCode.A)) {
            paddle.moverIzquierda();
        }
        if (teclasPresionadas.contains(KeyCode.RIGHT) || 
            teclasPresionadas.contains(KeyCode.D)) {
            paddle.moverDerecha(App.WIDTH);
        }
        
        actualizarPelotas();
        actualizarPowerUps();
        actualizarParticulas();
        actualizarEfectos();
        actualizarPanelFisica();
        verificarEstadoJuego();
    }
    
    private void actualizarPelotas() {
        Iterator<Ball> it = balls.iterator();
        
        while (it.hasNext()) {
            Ball ball = it.next();
            ball.mover();
            
            if (ball.getX() - Ball.RADIUS <= 0 || 
                ball.getX() + Ball.RADIUS >= App.WIDTH) {
                ball.rebotarHorizontal();
                contadorColisiones++;
            }
            
            if (ball.getY() - Ball.RADIUS <= 0) {
                ball.rebotarVertical();
                contadorColisiones++;
            }
            
            if (paddle.colisionaCon(ball) && ball.getVelocidadY() > 0) {
                ball.rebotarConPaddle(paddle);
                contadorColisiones++;
            }
            
            if (escudoActivo && ball.getY() + Ball.RADIUS >= escudo.getY() &&
                ball.getVelocidadY() > 0) {
                ball.rebotarVertical();
                contadorColisiones++;
            }
            
            for (Brick brick : bricks) {
                if (brick.colisionaCon(ball)) {
                    contadorColisiones++;
                    
                    if (!ball.esFuego()) {
                        determinarRebote(ball, brick);
                    }
                    
                    if (brick.recibirGolpe()) {
                        puntuacion += brick.getPuntos();
                        actualizarUI();
                        crearParticulas(brick);
                        
                        if (Math.random() < 0.2) {
                            crearPowerUp(brick.getX() + Brick.WIDTH / 2, 
                                        brick.getY() + Brick.HEIGHT / 2);
                        }
                    }
                    
                    if (!ball.esFuego()) {
                        ball.aumentarVelocidad();
                        break;
                    }
                }
            }
            
            if (ball.getY() + Ball.RADIUS >= App.HEIGHT - 50) {
                root.getChildren().remove(ball.getRectangle());
                it.remove();
            }
        }
        
        if (balls.isEmpty()) {
            perderVida();
        }
    }
    
    private void determinarRebote(Ball ball, Brick brick) {
        double ballCenterX = ball.getX();
        double ballCenterY = ball.getY();
        double brickCenterX = brick.getX() + Brick.WIDTH / 2;
        double brickCenterY = brick.getY() + Brick.HEIGHT / 2;
        
        double diffX = ballCenterX - brickCenterX;
        double diffY = ballCenterY - brickCenterY;
        
        if (Math.abs(diffX / Brick.WIDTH) > Math.abs(diffY / Brick.HEIGHT)) {
            ball.rebotarHorizontal();
        } else {
            ball.rebotarVertical();
        }
    }
    
    private void crearParticulas(Brick brick) {
        Color color = (Color) brick.getRectangle().getFill();
        double x = brick.getX() + Brick.WIDTH / 2;
        double y = brick.getY() + Brick.HEIGHT / 2;
        
        int cantidad = 15 + (int)(Math.random() * 6);
        for (int i = 0; i < cantidad; i++) {
            Particula p = new Particula(x, y, color);
            particulas.add(p);
            root.getChildren().add(p.getCircle());
        }
    }
    
    private void actualizarParticulas() {
        Iterator<Particula> it = particulas.iterator();
        while (it.hasNext()) {
            Particula p = it.next();
            p.actualizar();
            
            if (!p.estaViva()) {
                root.getChildren().remove(p.getCircle());
                it.remove();
            }
        }
    }
    
    private void crearPowerUp(double x, double y) {
        PowerUp.Tipo[] tipos = PowerUp.Tipo.values();
        PowerUp.Tipo tipoAleatorio = tipos[(int)(Math.random() * tipos.length)];
        
        PowerUp powerUp = new PowerUp(x, y, tipoAleatorio);
        powerUps.add(powerUp);
        root.getChildren().add(powerUp.getCircle());
    }
    
    private void actualizarPowerUps() {
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp pu = it.next();
            pu.mover();
            
            if (pu.colisionaConPaddle(paddle)) {
                aplicarPowerUp(pu);
                root.getChildren().remove(pu.getCircle());
                it.remove();
                continue;
            }
            
            if (pu.fueraDePantalla(App.HEIGHT)) {
                root.getChildren().remove(pu.getCircle());
                it.remove();
            }
        }
    }
    
    private void aplicarPowerUp(PowerUp pu) {
        labelPowerUp.setText("Power-Up: " + pu.getNombre());
        
        switch (pu.getTipo()) {
            case MULTI_BALL:
                if (!balls.isEmpty()) {
                    Ball original = balls.get(0);
                    Ball ball1 = new Ball(original.getX(), original.getY(),
                        original.getVelocidadX() + 2, original.getVelocidadY(), 
                        original.esFuego());
                    Ball ball2 = new Ball(original.getX(), original.getY(),
                        original.getVelocidadX() - 2, original.getVelocidadY(), 
                        original.esFuego());
                    balls.add(ball1);
                    balls.add(ball2);
                    root.getChildren().add(ball1.getRectangle());
                    root.getChildren().add(ball2.getRectangle());
                }
                break;
                
            case PADDLE_GRANDE:
                paddle.agrandar();
                tiempoPaddleGrande = 600;
                break;
                
            case BOLA_FUEGO:
                for (Ball b : balls) {
                    b.activarFuego();
                }
                tiempoFuego = 300;
                break;
                
            case ESCUDO:
                activarEscudo();
                tiempoEscudo = 600;
                break;
                
            case VIDA_EXTRA:
                if (vidas < 5) {
                    vidas++;
                    actualizarUI();
                }
                break;
                
            case GRAVEDAD:
                for (Ball b : balls) {
                    b.activarGravedad();
                }
                tiempoGravedad = 480;
                break;
        }
    }
    
    private void activarEscudo() {
        if (escudo != null) {
            root.getChildren().remove(escudo);
        }
        
        escudo = new Rectangle(0, App.HEIGHT - 55, App.WIDTH, 5);
        escudo.setFill(Color.DEEPSKYBLUE);
        escudo.setOpacity(0.7);
        escudoActivo = true;
        root.getChildren().add(escudo);
    }
    
    private void desactivarEscudo() {
        if (escudo != null) {
            root.getChildren().remove(escudo);
            escudo = null;
        }
        escudoActivo = false;
    }
    
    private void actualizarEfectos() {
        if (tiempoPaddleGrande > 0) {
            tiempoPaddleGrande--;
            if (tiempoPaddleGrande == 0) {
                paddle.restaurarTamanio();
                labelPowerUp.setText("");
            }
        }
        
        if (tiempoFuego > 0) {
            tiempoFuego--;
            if (tiempoFuego == 0) {
                for (Ball b : balls) {
                    b.desactivarFuego();
                }
                labelPowerUp.setText("");
            }
        }
        
        if (tiempoGravedad > 0) {
            tiempoGravedad--;
            if (tiempoGravedad == 0) {
                for (Ball b : balls) {
                    b.desactivarGravedad();
                }
                labelPowerUp.setText("");
            }
        }
        
        if (tiempoEscudo > 0) {
            tiempoEscudo--;
            if (tiempoEscudo == 0) {
                desactivarEscudo();
                labelPowerUp.setText("");
            }
        }
    }
    
    private void actualizarPanelFisica() {
        if (!balls.isEmpty()) {
            Ball ball = balls.get(0);
            labelVelocidad.setText(String.format("Velocidad: %.2f px/f", 
                ball.getVelocidadTotal()));
            labelAngulo.setText(String.format("Angulo: %.1f grados", 
                ball.getAngulo()));
            labelPelotas.setText("Pelotas: " + balls.size());
        }
        labelColisiones.setText("Colisiones: " + contadorColisiones);
    }
    
    private void perderVida() {
        vidas--;
        actualizarUI();
        
        tiempoPaddleGrande = 0;
        tiempoFuego = 0;
        tiempoGravedad = 0;
        tiempoEscudo = 0;
        paddle.restaurarTamanio();
        desactivarEscudo();
        labelPowerUp.setText("");
        
        if (vidas <= 0) {
            gameOver();
        } else {
            crearBall();
            paddle.resetear(App.WIDTH / 2);
            
            juegoActivo = false;
            labelMensaje.setText("Perdiste una vida! ESPACIO para continuar");
            labelMensaje.setVisible(true);
        }
    }
    
    private void verificarEstadoJuego() {
        boolean quedanLadrillos = false;
        for (Brick brick : bricks) {
            if (!brick.isDestruido()) {
                quedanLadrillos = true;
                break;
            }
        }
        
        if (!quedanLadrillos) {
            siguienteNivel();
        }
    }
    
    private void siguienteNivel() {
        nivel++;
        juegoActivo = false;
        
        for (Ball b : balls) {
            root.getChildren().remove(b.getRectangle());
        }
        balls.clear();
        
        for (PowerUp pu : powerUps) {
            root.getChildren().remove(pu.getCircle());
        }
        powerUps.clear();
        
        tiempoPaddleGrande = 0;
        tiempoFuego = 0;
        tiempoGravedad = 0;
        tiempoEscudo = 0;
        paddle.restaurarTamanio();
        desactivarEscudo();
        labelPowerUp.setText("");
        
        crearBall();
        paddle.resetear(App.WIDTH / 2);
        crearBricks();
        
        if (nivel % 3 == 0 && vidas < 5) {
            vidas++;
        }
        
        actualizarUI();
        labelMensaje.setText("NIVEL " + nivel + "! ESPACIO para continuar");
        labelMensaje.setVisible(true);
    }
    
    private void gameOver() {
        juegoActivo = false;
        labelMensaje.setText("GAME OVER - Puntuacion: " + puntuacion + " | R para reiniciar");
        labelMensaje.setLayoutX(App.WIDTH / 2 - 220);
        labelMensaje.setStyle("-fx-text-fill: #FF4444;");
        labelMensaje.setVisible(true);
    }
    
    private void reiniciarJuego() {
        puntuacion = 0;
        vidas = 3;
        nivel = 1;
        juegoActivo = false;
        juegoPausado = false;
        contadorColisiones = 0;
        
        for (Ball b : balls) {
            root.getChildren().remove(b.getRectangle());
        }
        balls.clear();
        
        for (PowerUp pu : powerUps) {
            root.getChildren().remove(pu.getCircle());
        }
        powerUps.clear();
        
        for (Particula p : particulas) {
            root.getChildren().remove(p.getCircle());
        }
        particulas.clear();
        
        tiempoPaddleGrande = 0;
        tiempoFuego = 0;
        tiempoGravedad = 0;
        tiempoEscudo = 0;
        paddle.restaurarTamanio();
        desactivarEscudo();
        labelPowerUp.setText("");
        
        crearBall();
        paddle.resetear(App.WIDTH / 2);
        crearBricks();
        
        actualizarUI();
        labelMensaje.setText("Presiona ESPACIO para comenzar");
        labelMensaje.setLayoutX(App.WIDTH / 2 - 180);
        labelMensaje.setStyle("-fx-text-fill: #FFD700;");
        labelMensaje.setVisible(true);
    }
    
    private void actualizarUI() {
        labelPuntuacion.setText("Puntuacion: " + puntuacion);
        labelNivel.setText("Nivel: " + nivel);
        
        StringBuilder corazones = new StringBuilder("Vidas: ");
        for (int i = 0; i < vidas; i++) {
            corazones.append("♥");
        }
        labelVidas.setText(corazones.toString());
    }
}