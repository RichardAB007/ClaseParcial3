import pygame
import random
import math
import sys
import os

# Inicialización de Pygame
pygame.init()
pygame.mixer.init()

ANCHO = 900
ALTO = 700
pantalla = pygame.display.set_mode((ANCHO, ALTO))
pygame.display.set_caption("DUCK HUNT - La Leyenda del Cazador")

# Colores
CIELO = (135, 206, 235)
VERDE_CESPED = (34, 139, 34)
VERDE_OSCURO = (0, 100, 0)
MARRON = (139, 69, 19)
BLANCO = (255, 255, 255)
NEGRO = (0, 0, 0)
AMARILLO = (255, 255, 0)
NARANJA = (255, 165, 0)
ROJO = (255, 0, 0)
AZUL = (0, 0, 255)
DORADO = (255, 215, 0)
PURPURA = (128, 0, 128)

# Reloj del juego
reloj = pygame.time.Clock()
FPS = 60

HISTORIA = {
    "intro": [
        "En el pueblo de Valle Verde, los patos magicos",
        "han sido hechizados por el brujo Malakai.",
        "",
        "Solo el legendario Cazador puede romper la maldicion",
        "capturando a los patos antes del amanecer.",
        "",
        "Tu fiel perro Rex te acompanara en esta mision.",
        "El destino del pueblo esta en tus manos..."
    ],
    1: {
        "titulo": "NIVEL 1: El Despertar",
        "descripcion": "Los primeros patos emergen del Lago Encantado.",
        "objetivo": "Familiarizate con tu punteria."
    },
    2: {
        "titulo": "NIVEL 2: El Bosque Oscuro",
        "descripcion": "Los patos huyen hacia el bosque maldito.",
        "objetivo": "Son mas rapidos entre los arboles."
    },
    3: {
        "titulo": "NIVEL 3: La Tormenta",
        "descripcion": "Una tormenta magica dificulta la caza.",
        "objetivo": "El viento los hace impredecibles."
    },
    4: {
        "titulo": "NIVEL 4: El Pantano",
        "descripcion": "El pantano de Malakai los protege.",
        "objetivo": "Aparecen en grupos mas grandes."
    },
    5: {
        "titulo": "NIVEL 5: La Guarida",
        "descripcion": "Estas cerca de la torre del brujo.",
        "objetivo": "Los patos estan desesperados por escapar."
    },
    6: {
        "titulo": "NIVEL 6: Malakai",
        "descripcion": "El brujo envia sus patos mas poderosos.",
        "objetivo": "Derrota al ejercito final y salva Valle Verde!"
    },
    "victoria": [
        "La maldicion ha sido rota!",
        "",
        "Los patos han vuelto a la normalidad",
        "y el brujo Malakai ha sido derrotado.",
        "",
        "El pueblo de Valle Verde te honra",
        "como el heroe legendario.",
        "",
        "Rex ladra de alegria... GUAU GUAU!"
    ]
}

def cargar_musica():
    """Intenta cargar la musica del juego"""
    ruta_musica = os.path.join(os.path.dirname(__file__), "musica_duck_hunt.mp3")
    if os.path.exists(ruta_musica):
        try:
            pygame.mixer.music.load(ruta_musica)
            pygame.mixer.music.set_volume(0.3)  # Volumen suave
            pygame.mixer.music.play(-1)  # Loop infinito
            return True
        except:
            pass
    return False

MUSICA_CARGADA = False


class Pato:
    """Clase que representa un pato enemigo"""
    
    def __init__(self, nivel):
        self.ancho = 50
        self.alto = 40
        self.x = random.randint(100, ANCHO - 150)
        self.y = random.randint(80, 250)
        
        # Velocidad basada en nivel
        velocidad_base = 2.5 + (nivel * 0.4)
        self.vel_x = random.choice([-1, 1]) * velocidad_base
        self.vel_y = random.choice([-1.5, -1, 1, 1.5])
        
        self.vivo = True
        self.cayendo = False
        self.vel_caida = 0
        self.animacion = 0
        self.tiempo_animacion = 0
        self.direccion = 1 if self.vel_x > 0 else -1
        self.tiempo_escape = 0
        self.escapando = False
        self.nivel = nivel
        
        self.color_cuerpo = self._color_por_nivel(nivel)
        
    def _color_por_nivel(self, nivel):
        colores = {
            1: MARRON,
            2: (100, 60, 30),      # Marron oscuro
            3: (70, 70, 120),      # Azul grisaceo
            4: (60, 100, 60),      # Verde pantano
            5: (120, 50, 50),      # Rojo oscuro
            6: (80, 0, 80)         # Purpura oscuro (patos de Malakai)
        }
        return colores.get(nivel, MARRON)
        
    def actualizar(self):
        if self.cayendo:
            self.vel_caida += 0.5
            self.y += self.vel_caida
            return self.y < ALTO
        
        if self.escapando:
            self.y -= 5
            return self.y > -50
        
        # Movimiento normal
        self.x += self.vel_x
        self.y += self.vel_y
        
        if self.nivel == 3:
            if random.random() < 0.05:
                self.vel_x += random.uniform(-1, 1)
                self.vel_y += random.uniform(-0.5, 0.5)
        
        if self.x <= 50:
            self.x = 50
            self.vel_x = abs(self.vel_x)
            self.direccion = 1
        elif self.x >= ANCHO - self.ancho - 50:
            self.x = ANCHO - self.ancho - 50
            self.vel_x = -abs(self.vel_x)
            self.direccion = -1
            
        if self.y <= 50:
            self.y = 50
            self.vel_y = abs(self.vel_y)
        elif self.y >= 380:
            self.y = 380
            self.vel_y = -abs(self.vel_y)
            
        if random.random() < 0.02:
            self.vel_y = random.choice([-1.5, -1, 1, 1.5])
            
        self.tiempo_animacion += 1
        if self.tiempo_animacion >= 8:
            self.animacion = (self.animacion + 1) % 3
            self.tiempo_animacion = 0
            
        self.tiempo_escape += 1
        if self.tiempo_escape > 480:
            self.escapando = True
            
        return True
    
    def dibujar(self, superficie):
        color_cuerpo = self.color_cuerpo if not self.cayendo else ROJO
        
        if self.cayendo:
            pygame.draw.ellipse(superficie, color_cuerpo, 
                              (self.x, self.y, self.ancho, self.alto))
            pygame.draw.line(superficie, NEGRO, 
                           (self.x + 35, self.y + 10), (self.x + 42, self.y + 18), 2)
            pygame.draw.line(superficie, NEGRO, 
                           (self.x + 42, self.y + 10), (self.x + 35, self.y + 18), 2)
        else:
            pygame.draw.ellipse(superficie, color_cuerpo, 
                              (self.x, self.y, self.ancho, self.alto))
            
            color_cabeza = (0, 128, 0) if self.nivel < 6 else PURPURA
            pygame.draw.circle(superficie, color_cabeza, 
                             (self.x + 40, self.y + 12), 12)
            
            pico_x = self.x + 50 if self.direccion > 0 else self.x - 5
            pygame.draw.polygon(superficie, NARANJA, [
                (self.x + 40, self.y + 12),
                (pico_x, self.y + 8),
                (pico_x, self.y + 16)
            ])
            
            ojo_x = self.x + 42 if self.direccion > 0 else self.x + 38
            color_ojo = ROJO if self.nivel == 6 else BLANCO
            pygame.draw.circle(superficie, color_ojo, (ojo_x, self.y + 10), 4)
            pygame.draw.circle(superficie, NEGRO, (ojo_x, self.y + 10), 2)
            
            ala_offset = [-5, 0, 5][self.animacion]
            pygame.draw.ellipse(superficie, color_cuerpo, 
                              (self.x + 10, self.y - 10 + ala_offset, 25, 15))
    
    def colision(self, pos_x, pos_y, radio=35):
        centro_x = self.x + self.ancho // 2
        centro_y = self.y + self.alto // 2
        distancia = math.sqrt((pos_x - centro_x)**2 + (pos_y - centro_y)**2)
        return distancia < radio and self.vivo and not self.cayendo


class Mira:
    """Clase que representa la mira del jugador"""
    
    def __init__(self):
        self.x = ANCHO // 2
        self.y = ALTO // 2 - 100
        self.velocidad = 8
        
    def mover(self, teclas):
        if teclas[pygame.K_LEFT] or teclas[pygame.K_a]:
            self.x -= self.velocidad
        if teclas[pygame.K_RIGHT] or teclas[pygame.K_d]:
            self.x += self.velocidad
        if teclas[pygame.K_UP] or teclas[pygame.K_w]:
            self.y -= self.velocidad
        if teclas[pygame.K_DOWN] or teclas[pygame.K_s]:
            self.y += self.velocidad
            
        self.x = max(30, min(ANCHO - 30, self.x))
        self.y = max(30, min(ALTO - 120, self.y))
        
    def dibujar(self, superficie):
        pygame.draw.circle(superficie, ROJO, (self.x, self.y), 20, 2)
        pygame.draw.circle(superficie, ROJO, (self.x, self.y), 5)
        pygame.draw.line(superficie, ROJO, (self.x - 25, self.y), (self.x + 25, self.y), 2)
        pygame.draw.line(superficie, ROJO, (self.x, self.y - 25), (self.x, self.y + 25), 2)


class Perro:
    """Clase que representa al perro Rex"""
    
    def __init__(self):
        self.x = ANCHO // 2
        self.y = ALTO - 150
        self.estado = "oculto"
        self.tiempo_mostrar = 0
        self.pato_recogido = False
        
    def mostrar(self, exito):
        self.estado = "celebrando" if exito else "burla"
        self.tiempo_mostrar = 90
        self.pato_recogido = exito
        
    def actualizar(self):
        if self.tiempo_mostrar > 0:
            self.tiempo_mostrar -= 1
            if self.tiempo_mostrar <= 0:
                self.estado = "oculto"
                
    def dibujar(self, superficie):
        if self.estado == "oculto":
            return
            
        pygame.draw.ellipse(superficie, MARRON, (self.x - 25, self.y, 50, 35))
        pygame.draw.circle(superficie, MARRON, (self.x, self.y - 10), 20)
        pygame.draw.ellipse(superficie, (101, 67, 33), (self.x - 25, self.y - 25, 15, 25))
        pygame.draw.ellipse(superficie, (101, 67, 33), (self.x + 10, self.y - 25, 15, 25))
        pygame.draw.ellipse(superficie, (210, 180, 140), (self.x - 10, self.y - 5, 20, 15))
        pygame.draw.circle(superficie, NEGRO, (self.x, self.y - 2), 5)
        
        if self.estado == "celebrando":
            pygame.draw.arc(superficie, NEGRO, (self.x - 15, self.y - 20, 12, 12), 0, 3.14, 2)
            pygame.draw.arc(superficie, NEGRO, (self.x + 3, self.y - 20, 12, 12), 0, 3.14, 2)
            pygame.draw.ellipse(superficie, (139, 90, 43), (self.x - 15, self.y + 5, 30, 20))
        else:
            pygame.draw.circle(superficie, NEGRO, (self.x - 8, self.y - 15), 5)
            pygame.draw.circle(superficie, NEGRO, (self.x + 8, self.y - 15), 5)
            pygame.draw.arc(superficie, NEGRO, (self.x - 10, self.y, 20, 10), 3.14, 0, 2)


class Juego:
    """Clase principal que controla el juego"""
    
    def __init__(self):
        self.reiniciar_juego()
        self.fuente_grande = pygame.font.Font(None, 74)
        self.fuente_media = pygame.font.Font(None, 48)
        self.fuente_pequena = pygame.font.Font(None, 36)
        self.fuente_historia = pygame.font.Font(None, 32)
        
    def reiniciar_juego(self):
        self.puntaje = 0
        self.vidas = 3
        self.nivel = 1
        self.patos = []
        self.mira = Mira()
        self.perro = Perro()
        self.balas = 3
        self.patos_nivel = 0
        self.patos_cazados = 0
        self.estado = "intro_nivel"  # intro_nivel, jugando, nivel_completado, game_over, victoria
        self.tiempo_estado = 0
        self.disparos = []
        self.tiempo_spawn = 60
        
    def generar_pato(self):
        max_patos = 2 if self.nivel < 4 else 3
        if len(self.patos) < min(max_patos, self.nivel):
            self.patos.append(Pato(self.nivel))
            
    def disparar(self):
        if self.balas > 0 and self.estado == "jugando":
            self.balas -= 1
            impacto = False
            
            self.disparos.append({
                'x': self.mira.x,
                'y': self.mira.y,
                'tiempo': 10
            })
            
            for pato in self.patos:
                if pato.colision(self.mira.x, self.mira.y):
                    pato.vivo = False
                    pato.cayendo = True
                    self.puntaje += 100 * self.nivel
                    self.patos_cazados += 1
                    impacto = True
                    break
                    
            return impacto
        return False
        
    def actualizar(self):
        if self.estado == "intro_nivel":
            self.tiempo_estado += 1
            if self.tiempo_estado > 180:  # 3 segundos
                self.estado = "jugando"
                self.tiempo_estado = 0
            return
            
        if self.estado not in ["jugando"]:
            self.tiempo_estado += 1
            if self.tiempo_estado > 120:
                if self.estado == "nivel_completado":
                    self.nivel += 1
                    if self.nivel > 6:  # Ahora son 6 niveles
                        self.estado = "victoria"
                    else:
                        self.patos_nivel = 0
                        self.patos_cazados = 0
                        self.patos = []
                        self.balas = 3
                        self.tiempo_spawn = 60
                        self.estado = "intro_nivel"  # Mostrar intro del nuevo nivel
                        self.tiempo_estado = 0
            return
        
        if self.tiempo_spawn > 0:
            self.tiempo_spawn -= 1
            if self.tiempo_spawn <= 0:
                self.generar_pato()
            return
            
        for pato in self.patos[:]:
            if not pato.actualizar():
                if pato.cayendo:
                    self.perro.mostrar(True)
                else:
                    self.vidas -= 1
                    self.perro.mostrar(False)
                self.patos.remove(pato)
                self.patos_nivel += 1
                self.balas = 3
                
        if self.balas <= 0 and len(self.patos) > 0 and all(p.vivo and not p.cayendo for p in self.patos):
            for pato in self.patos:
                pato.escapando = True
                
        if len(self.patos) == 0 and self.patos_nivel < 5 + self.nivel:
            self.generar_pato()
            
        if self.patos_nivel >= 5 + self.nivel and len(self.patos) == 0:
            if self.patos_cazados >= (5 + self.nivel) // 2:
                self.estado = "nivel_completado"
                self.tiempo_estado = 0
            else:
                self.vidas -= 1
                if self.vidas <= 0:
                    self.estado = "game_over"
                else:
                    self.patos_nivel = 0
                    self.patos_cazados = 0
                    
        if self.vidas <= 0:
            self.estado = "game_over"
            self.tiempo_estado = 0
            
        self.perro.actualizar()
        
        for disparo in self.disparos[:]:
            disparo['tiempo'] -= 1
            if disparo['tiempo'] <= 0:
                self.disparos.remove(disparo)
    
    def dibujar_fondo(self):
        # Colores de cielo segun nivel
        colores_cielo = {
            1: (135, 206, 235),   # Cielo normal (lago)
            2: (70, 90, 70),      # Bosque oscuro
            3: (100, 100, 130),   # Tormenta
            4: (80, 100, 80),     # Pantano
            5: (60, 50, 70),      # Guarida (atardecer oscuro)
            6: (40, 20, 50)       # Malakai (noche)
        }
        color_base = colores_cielo.get(self.nivel, CIELO)
        
        for i in range(480):
            r = max(0, color_base[0] - i//10)
            g = max(0, color_base[1] - i//10)
            b = max(0, color_base[2] - i//12)
            pygame.draw.line(pantalla, (r, g, b), (0, i), (ANCHO, i))
        
        if self.nivel == 3 and random.random() < 0.02:
            pygame.draw.rect(pantalla, BLANCO, (0, 0, ANCHO, 480))
            
        # Nubes (diferentes segun nivel)
        if self.nivel <= 2:
            pygame.draw.ellipse(pantalla, BLANCO, (100, 80, 100, 50))
            pygame.draw.ellipse(pantalla, BLANCO, (130, 60, 80, 50))
            pygame.draw.ellipse(pantalla, BLANCO, (550, 100, 120, 60))
        elif self.nivel == 3:
            # Nubes de tormenta
            pygame.draw.ellipse(pantalla, (80, 80, 80), (80, 60, 150, 80))
            pygame.draw.ellipse(pantalla, (60, 60, 60), (500, 40, 180, 100))
        elif self.nivel >= 5:
            # Nubes oscuras
            pygame.draw.ellipse(pantalla, (50, 40, 60), (100, 80, 120, 60))
            pygame.draw.ellipse(pantalla, (40, 30, 50), (550, 60, 140, 70))
            
        # Vegetacion segun nivel
        colores_vegetacion = {
            1: (VERDE_OSCURO, VERDE_CESPED),
            2: (30, 60, 30), (20, 80, 20),
            3: (40, 70, 40), (30, 90, 30),
            4: (50, 80, 50), (40, 70, 40),
            5: (40, 50, 40), (30, 40, 30),
            6: (30, 20, 40), (20, 15, 30),
        }
        
        color_arbusto = VERDE_OSCURO if self.nivel < 5 else (40, 30, 50)
        color_cesped = VERDE_CESPED if self.nivel < 5 else (30, 50, 30)
        
        for i in range(0, ANCHO, 60):
            pygame.draw.circle(pantalla, color_arbusto, (i + 30, 500), 45)
            pygame.draw.circle(pantalla, color_arbusto, (i, 510), 40)
            pygame.draw.circle(pantalla, color_arbusto, (i + 60, 510), 40)
            
        pygame.draw.rect(pantalla, color_cesped, (0, 530, ANCHO, 170))
        
        for i in range(0, ANCHO, 15):
            altura = random.randint(10, 25)
            pygame.draw.line(pantalla, color_arbusto, (i, 530), (i + 5, 530 - altura), 2)
            
    def dibujar_hud(self):
        pygame.draw.rect(pantalla, (50, 50, 50), (0, ALTO - 90, ANCHO, 90))
        pygame.draw.rect(pantalla, (100, 100, 100), (0, ALTO - 90, ANCHO, 5))
        
        texto_puntaje = self.fuente_pequena.render(f"PUNTAJE: {self.puntaje}", True, BLANCO)
        pantalla.blit(texto_puntaje, (30, ALTO - 75))
        
        info_nivel = HISTORIA.get(self.nivel, {})
        titulo_nivel = info_nivel.get("titulo", f"NIVEL {self.nivel}")
        texto_nivel = self.fuente_pequena.render(titulo_nivel.split(":")[0], True, AMARILLO)
        pantalla.blit(texto_nivel, (30, ALTO - 45))
        
        for i in range(self.vidas):
            pygame.draw.polygon(pantalla, ROJO, [
                (ANCHO - 120 + i * 35, ALTO - 55),
                (ANCHO - 110 + i * 35, ALTO - 65),
                (ANCHO - 100 + i * 35, ALTO - 55),
                (ANCHO - 110 + i * 35, ALTO - 40)
            ])
            
        balas_inicio_x = ANCHO // 2 - 40
        for i in range(self.balas):
            pygame.draw.rect(pantalla, AMARILLO, (balas_inicio_x + i * 30, ALTO - 70, 10, 28))
            pygame.draw.ellipse(pantalla, NARANJA, (balas_inicio_x - 2 + i * 30, ALTO - 78, 14, 12))
            
        progreso = f"PATOS: {self.patos_cazados}/{5 + self.nivel}"
        texto_progreso = self.fuente_pequena.render(progreso, True, BLANCO)
        pantalla.blit(texto_progreso, (ANCHO // 2 - texto_progreso.get_width() // 2, ALTO - 40))
        
    def dibujar(self):
        self.dibujar_fondo()
        
        for pato in self.patos:
            pato.dibujar(pantalla)
            
        self.perro.dibujar(pantalla)
        
        for disparo in self.disparos:
            pygame.draw.circle(pantalla, AMARILLO, (disparo['x'], disparo['y']), 
                             15 - disparo['tiempo'], 3)
            
        self.mira.dibujar(pantalla)
        self.dibujar_hud()
        
        if self.estado == "intro_nivel":
            overlay = pygame.Surface((ANCHO, ALTO))
            overlay.fill(NEGRO)
            overlay.set_alpha(200)
            pantalla.blit(overlay, (0, 0))
            
            info = HISTORIA.get(self.nivel, {})
            
            # Titulo del nivel
            titulo = info.get("titulo", f"NIVEL {self.nivel}")
            texto_titulo = self.fuente_grande.render(titulo, True, DORADO)
            pantalla.blit(texto_titulo, (ANCHO // 2 - texto_titulo.get_width() // 2, 180))
            
            # Descripcion
            desc = info.get("descripcion", "")
            texto_desc = self.fuente_historia.render(desc, True, BLANCO)
            pantalla.blit(texto_desc, (ANCHO // 2 - texto_desc.get_width() // 2, 280))
            
            # Objetivo
            obj = info.get("objetivo", "")
            texto_obj = self.fuente_historia.render(obj, True, AMARILLO)
            pantalla.blit(texto_obj, (ANCHO // 2 - texto_obj.get_width() // 2, 340))
            
            # Indicador de espera
            puntos = "." * (1 + (self.tiempo_estado // 30) % 3)
            texto_espera = self.fuente_pequena.render(f"Preparate{puntos}", True, BLANCO)
            pantalla.blit(texto_espera, (ANCHO // 2 - texto_espera.get_width() // 2, 450))
        
        elif self.estado == "nivel_completado":
            overlay = pygame.Surface((ANCHO, ALTO))
            overlay.fill(NEGRO)
            overlay.set_alpha(128)
            pantalla.blit(overlay, (0, 0))
            
            texto = self.fuente_grande.render(f"NIVEL {self.nivel} COMPLETADO!", True, AMARILLO)
            pantalla.blit(texto, (ANCHO // 2 - texto.get_width() // 2, ALTO // 2 - 50))
            
            bonus = self.patos_cazados * 50
            texto_bonus = self.fuente_media.render(f"Bonus: +{bonus} puntos", True, BLANCO)
            pantalla.blit(texto_bonus, (ANCHO // 2 - texto_bonus.get_width() // 2, ALTO // 2 + 20))
            
        elif self.estado == "game_over":
            overlay = pygame.Surface((ANCHO, ALTO))
            overlay.fill(NEGRO)
            overlay.set_alpha(180)
            pantalla.blit(overlay, (0, 0))
            
            texto = self.fuente_grande.render("GAME OVER", True, ROJO)
            pantalla.blit(texto, (ANCHO // 2 - texto.get_width() // 2, ALTO // 2 - 100))
            
            texto_historia = self.fuente_historia.render("La maldicion prevalece sobre Valle Verde...", True, BLANCO)
            pantalla.blit(texto_historia, (ANCHO // 2 - texto_historia.get_width() // 2, ALTO // 2 - 30))
            
            texto_puntaje = self.fuente_media.render(f"Puntaje Final: {self.puntaje}", True, BLANCO)
            pantalla.blit(texto_puntaje, (ANCHO // 2 - texto_puntaje.get_width() // 2, ALTO // 2 + 30))
            
            texto_reinicio = self.fuente_pequena.render("Presiona ESPACIO para reintentar", True, AMARILLO)
            pantalla.blit(texto_reinicio, (ANCHO // 2 - texto_reinicio.get_width() // 2, ALTO // 2 + 90))
            
        elif self.estado == "victoria":
            overlay = pygame.Surface((ANCHO, ALTO))
            overlay.fill(NEGRO)
            overlay.set_alpha(180)
            pantalla.blit(overlay, (0, 0))
            
            texto = self.fuente_grande.render("VICTORIA!", True, DORADO)
            pantalla.blit(texto, (ANCHO // 2 - texto.get_width() // 2, 100))
            
            y_pos = 200
            for linea in HISTORIA["victoria"]:
                if linea:
                    texto_linea = self.fuente_historia.render(linea, True, BLANCO)
                    pantalla.blit(texto_linea, (ANCHO // 2 - texto_linea.get_width() // 2, y_pos))
                y_pos += 35
            
            texto_puntaje = self.fuente_media.render(f"Puntaje Final: {self.puntaje}", True, DORADO)
            pantalla.blit(texto_puntaje, (ANCHO // 2 - texto_puntaje.get_width() // 2, y_pos + 20))
            
            texto_reinicio = self.fuente_pequena.render("Presiona ESPACIO para jugar de nuevo", True, AMARILLO)
            pantalla.blit(texto_reinicio, (ANCHO // 2 - texto_reinicio.get_width() // 2, y_pos + 80))


def mostrar_pantalla_inicio():
    """Muestra la pantalla de inicio con la historia"""
    global MUSICA_CARGADA
    
    fuente_titulo = pygame.font.Font(None, 100)
    fuente_subtitulo = pygame.font.Font(None, 36)
    fuente_historia = pygame.font.Font(None, 30)
    
    # Intentar cargar musica
    MUSICA_CARGADA = cargar_musica()
    
    esperando = True
    animacion = 0
    mostrando_historia = False
    
    while esperando:
        for evento in pygame.event.get():
            if evento.type == pygame.QUIT:
                return False
            if evento.type == pygame.KEYDOWN:
                if evento.key == pygame.K_SPACE:
                    if mostrando_historia:
                        esperando = False
                    else:
                        mostrando_historia = True
                if evento.key == pygame.K_ESCAPE:
                    return False
                        
        pantalla.fill((20, 30, 50))
        animacion += 0.05
        
        if not mostrando_historia:
            # Pantalla de titulo
            offset_y = math.sin(animacion) * 10
            
            titulo = fuente_titulo.render("DUCK HUNT", True, DORADO)
            sombra = fuente_titulo.render("DUCK HUNT", True, NEGRO)
            pantalla.blit(sombra, (ANCHO // 2 - titulo.get_width() // 2 + 4, 100 + offset_y + 4))
            pantalla.blit(titulo, (ANCHO // 2 - titulo.get_width() // 2, 100 + offset_y))
            
            subtitulo = fuente_subtitulo.render("~ La Leyenda del Cazador ~", True, BLANCO)
            pantalla.blit(subtitulo, (ANCHO // 2 - subtitulo.get_width() // 2, 200))
            
            # Pato animado
            pato_x = ANCHO // 2 - 25 + math.sin(animacion * 2) * 50
            pato_y = 280 + math.cos(animacion * 2) * 20
            pygame.draw.ellipse(pantalla, MARRON, (pato_x, pato_y, 50, 40))
            pygame.draw.circle(pantalla, (0, 128, 0), (pato_x + 40, pato_y + 12), 12)
            pygame.draw.polygon(pantalla, NARANJA, [
                (pato_x + 40, pato_y + 12),
                (pato_x + 55, pato_y + 8),
                (pato_x + 55, pato_y + 16)
            ])
            
            instrucciones = [
                "CONTROLES:",
                "",
                "Flechas o WASD - Mover mira",
                "ESPACIO - Disparar",
                "ESC - Salir",
            ]
            
            y_pos = 380
            for linea in instrucciones:
                if linea == "CONTROLES:":
                    texto = fuente_subtitulo.render(linea, True, AMARILLO)
                elif linea == "":
                    y_pos += 10
                    continue
                else:
                    texto = fuente_subtitulo.render(linea, True, BLANCO)
                pantalla.blit(texto, (ANCHO // 2 - texto.get_width() // 2, y_pos))
                y_pos += 35
            
            # Indicador de musica
            if MUSICA_CARGADA:
                texto_musica = fuente_historia.render("Musica activada", True, (100, 200, 100))
            else:
                texto_musica = fuente_historia.render("Musica: coloca 'musica_duck_hunt.mp3' en /scripts", True, (200, 150, 100))
            pantalla.blit(texto_musica, (ANCHO // 2 - texto_musica.get_width() // 2, ALTO - 100))
            
            y_pos += 40
            if int(animacion * 4) % 2 == 0:
                texto_inicio = fuente_subtitulo.render("Presiona ESPACIO para ver la historia", True, BLANCO)
            else:
                texto_inicio = fuente_subtitulo.render("Presiona ESPACIO para ver la historia", True, AMARILLO)
            pantalla.blit(texto_inicio, (ANCHO // 2 - texto_inicio.get_width() // 2, y_pos))
        
        else:
            # Pantalla de historia
            titulo_historia = fuente_subtitulo.render("LA LEYENDA", True, DORADO)
            pantalla.blit(titulo_historia, (ANCHO // 2 - titulo_historia.get_width() // 2, 80))
            
            y_pos = 160
            for linea in HISTORIA["intro"]:
                if linea:
                    texto = fuente_historia.render(linea, True, BLANCO)
                    pantalla.blit(texto, (ANCHO // 2 - texto.get_width() // 2, y_pos))
                y_pos += 40
            
            # Perro Rex
            perro_x = ANCHO // 2
            perro_y = y_pos + 30
            pygame.draw.ellipse(pantalla, MARRON, (perro_x - 25, perro_y, 50, 35))
            pygame.draw.circle(pantalla, MARRON, (perro_x, perro_y - 10), 20)
            pygame.draw.ellipse(pantalla, (101, 67, 33), (perro_x - 25, perro_y - 25, 15, 25))
            pygame.draw.ellipse(pantalla, (101, 67, 33), (perro_x + 10, perro_y - 25, 15, 25))
            pygame.draw.arc(pantalla, NEGRO, (perro_x - 15, perro_y - 20, 12, 12), 0, 3.14, 2)
            pygame.draw.arc(pantalla, NEGRO, (perro_x + 3, perro_y - 20, 12, 12), 0, 3.14, 2)
            
            # Nombre del perro
            texto_rex = fuente_historia.render("Rex", True, AMARILLO)
            pantalla.blit(texto_rex, (perro_x - texto_rex.get_width() // 2, perro_y + 45))
            
            if int(animacion * 4) % 2 == 0:
                texto_inicio = fuente_subtitulo.render("Presiona ESPACIO para comenzar", True, BLANCO)
            else:
                texto_inicio = fuente_subtitulo.render("Presiona ESPACIO para comenzar", True, DORADO)
            pantalla.blit(texto_inicio, (ANCHO // 2 - texto_inicio.get_width() // 2, ALTO - 80))
            
        pygame.display.flip()
        reloj.tick(FPS)
        
    return True


def main():
    """Funcion principal del juego"""
    if not mostrar_pantalla_inicio():
        pygame.quit()
        sys.exit()
        
    juego = Juego()
    corriendo = True
    
    while corriendo:
        for evento in pygame.event.get():
            if evento.type == pygame.QUIT:
                corriendo = False
            if evento.type == pygame.KEYDOWN:
                if evento.key == pygame.K_SPACE:
                    if juego.estado == "jugando":
                        juego.disparar()
                    elif juego.estado in ["game_over", "victoria"]:
                        juego.reiniciar_juego()
                if evento.key == pygame.K_ESCAPE:
                    corriendo = False
                    
        teclas = pygame.key.get_pressed()
        
        if juego.estado == "jugando":
            juego.mira.mover(teclas)
            
        juego.actualizar()
        juego.dibujar()
        
        pygame.display.flip()
        reloj.tick(FPS)
        
    pygame.quit()
    sys.exit()


if __name__ == "__main__":
    main()