class AnimalThread extends Thread {
    private final String animalName;
    private volatile int priority;
    private volatile int meters;

    public AnimalThread(String name, int priority) {
        super(name);
        animalName = name;
        changePriority(priority);
    }

    public void changePriority(int value) {
        setPriority(value);
        priority = getPriority();
    }

    public int getMeters() {
        return meters;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= 100; i++) {
                // Чем выше приоритет, тем короче пауза между шагами
                Thread.sleep(120 - priority * 10);
                meters = i;
            }
            System.out.println(animalName + " на финише!");
        } catch (InterruptedException e) {
            System.out.println("Остановлен поток: " + animalName);
        }
    }
}

public class RabbitAndTurtle {
    public static void main(String[] args) throws InterruptedException {
        AnimalThread rabbit = new AnimalThread("Кролик", 10);
        AnimalThread turtle = new AnimalThread("Черепаха", 1);

        rabbit.start();
        turtle.start();

        while (rabbit.isAlive() && turtle.isAlive()) {
            int r = rabbit.getMeters();
            int t = turtle.getMeters();
            System.out.println("Кролик: " + r + " м, Черепаха: " + t + " м");

            // Если разрыв достиг 10 метров, ускоряем отстающего
            if (r - t >= 10 && turtle.getPriority() == 1) {
                rabbit.changePriority(1);
                turtle.changePriority(10);
                System.out.println("Повышаем приоритет черепахи");
            } else if (t - r >= 10 && rabbit.getPriority() == 1) {
                turtle.changePriority(1);
                rabbit.changePriority(10);
                System.out.println("Повышаем приоритет кролика");
            }
            Thread.sleep(100);
        }

        rabbit.join();
        turtle.join();
        System.out.println("Гонка окончена");
    }
}
