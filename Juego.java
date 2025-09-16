import java.util.Random; // Para generar ataques aleatorios
import java.util.concurrent.TimeUnit; // Para pausar los ataques simulando tiempo real

public class Juego {

    // Clase base para cualquier luchador (jugador o enemigo)
    public static class Fighter {
        protected String name; // Nombre del luchador
        protected int hp; // Vida actual
        protected int maxHp; // Vida máxima

        // Constructor: inicializa nombre y puntos de vida
        public Fighter(String name, int hp) {
            this.name = name;
            this.hp = hp;
            this.maxHp = hp;
        }

        // Método sincronizado: recibir daño
        public synchronized void takeDamage(int amount, String attacker) {
            if (!isAlive()) return; // Si ya está muerto, no recibe daño

            hp -= amount; // Restar vida
            if (hp < 0) hp = 0; // Evitar valores negativos

            // Construir la barra de vida visual
            StringBuilder bar = new StringBuilder("[");
            int total = 20; // Tamaño fijo de la barra
            int filled = (int) Math.round(((double) hp / maxHp) * total);
            for (int i = 0; i < total; i++) {
                bar.append(i < filled ? '=' : ' '); // '=' relleno, ' ' vacío
            }
            bar.append("]");

            // Mostrar en consola quién golpeó y la vida restante
            System.out.println(attacker + " golpea a " + name + " por " + amount + " de daño.");
            System.out.println("-> Vida de " + name + ": " + hp + " " + bar);
        }

        // Verifica si el luchador sigue vivo
        public synchronized boolean isAlive() {
            return hp > 0;
        }

        // Obtener puntos de vida actuales
        public synchronized int getHp() {
            return hp;
        }
    }

    // Clase Attacker: luchador que ataca dentro de un hilo
    public static class Attacker extends Fighter implements Runnable {
        private final Fighter[] targets; // A quién puede atacar
        private final int attackPower; // Daño por golpe
        private final int attacks; // Número de ataques que puede hacer

        // Constructor: recibe nombre, vida, objetivos, poder y ataques máximos
        public Attacker(String name, int hp, Fighter[] targets, int attackPower, int attacks) {
            super(name, hp);
            this.targets = targets;
            this.attackPower = attackPower;
            this.attacks = attacks;
        }

        @Override
        public void run() {
            Random rand = new Random(); // para elegir objetivos
            for (int i = 0; i < attacks; i++) {
                // Si ya murió, detiene su ataque
                if (!isAlive()) {
                    System.out.println(name + " ha caído y no puede seguir atacando.");
                    break;
                }

                // Si todos los rivales están muertos, termina
                if (!anyAlive(targets)) {
                    System.out.println(name + " ve que ya no hay rivales vivos.");
                    break;
                }

                // Selecciona un objetivo vivo aleatoriamente
                Fighter target = null;
                while (target == null) {
                    Fighter candidate = targets[rand.nextInt(targets.length)];
                    if (candidate.isAlive()) {
                        target = candidate;
                    }
                }

                // Aplica el ataque
                target.takeDamage(attackPower, name);

                // Pausa para simular tiempo real
                try {
                    TimeUnit.MILLISECONDS.sleep(600);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            // Mensaje final de que terminó sus ataques
            System.out.println(name + " terminó sus ataques.");
        }

        // Verifica si algún luchador del equipo rival sigue vivo
        private boolean anyAlive(Fighter[] fighters) {
            for (Fighter f : fighters) {
                if (f.isAlive()) return true;
            }
            return false;
        }
    }

    // Método principal: organiza y ejecuta la pelea
    public static void main(String[] args) {
        System.out.println("=== Arena 2 vs 2 (Jugadores vs Enemigos) ===");

        // Crear arrays vacíos para equipos
        Fighter[] jugadores = new Fighter[2];
        Fighter[] enemigos = new Fighter[2];

        // Crear luchadores: se les pasa a quién van a atacar
        Attacker guerrero = new Attacker("Guerrero", 100, enemigos, 12, 8);
        Attacker mago = new Attacker("Mago", 80, enemigos, 18, 6);

        Attacker goblin = new Attacker("Goblin", 90, jugadores, 10, 7);
        Attacker espectro = new Attacker("Espectro", 120, jugadores, 15, 5);

        // Asignar luchadores a cada equipo
        jugadores[0] = guerrero;
        jugadores[1] = mago;

        enemigos[0] = goblin;
        enemigos[1] = espectro;

        // Crear hilos para simular ataques simultáneos
        Thread tGuerrero = new Thread(guerrero);
        Thread tMago = new Thread(mago);
        Thread tGoblin = new Thread(goblin);
        Thread tEspectro = new Thread(espectro);

        // Iniciar los hilos (empieza la batalla)
        tGuerrero.start();
        tMago.start();
        tGoblin.start();
        tEspectro.start();

        try {
            // Esperar a que todos terminen
            tGuerrero.join();
            tMago.join();
            tGoblin.join();
            tEspectro.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Mostrar resultados finales
        System.out.println("\n=== Resultado Final ===");
        System.out.println(guerrero.name + " HP: " + guerrero.getHp());
        System.out.println(mago.name + " HP: " + mago.getHp());
        System.out.println(goblin.name + " HP: " + goblin.getHp());
        System.out.println(espectro.name + " HP: " + espectro.getHp());

        // Verificar quién quedó vivo
        boolean jugadoresVivos = guerrero.isAlive() || mago.isAlive();
        // boolean enemigosVivos = goblin.isAlive() || espectro.isAlive();

        // Contar vivos en cada equipo
        int vivosJugadores = (guerrero.isAlive() ? 1 : 0) + (mago.isAlive() ? 1 : 0);
        int vivosEnemigos = (goblin.isAlive() ? 1 : 0) + (espectro.isAlive() ? 1 : 0);

        // Determinar ganador
        if (vivosJugadores > 0 && vivosEnemigos == 0) {
            System.out.println("¡Los jugadores ganaron!");
        } else if (vivosEnemigos > 0 && vivosJugadores == 0) {
            System.out.println("¡Los enemigos ganaron!");
        } else if (vivosJugadores > 0 && vivosEnemigos > 0) {
            // Si ambos tienen sobrevivientes -> gana el que tenga más vida total
            int totalHPJugadores = guerrero.getHp() + mago.getHp();
            int totalHPEnemigos = goblin.getHp() + espectro.getHp();

            if (totalHPJugadores > totalHPEnemigos) {
                System.out.println("¡Los jugadores ganaron por resistencia!");
            } else if (totalHPEnemigos > totalHPJugadores) {
                System.out.println("¡Los enemigos ganaron por resistencia!");
            } else {
                System.out.println("¡Empate técnico! Ambos bandos quedaron igualados.");
            }
        } else {
            // Nadie sobrevivió
            System.out.println("¡Empate! Todos cayeron en la arena.");
        }
    }
}
