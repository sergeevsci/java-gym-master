package ru.yandex.practicum.gym;

public class CoachCountSession implements Comparable<CoachCountSession> {
    // Тренер
    private Coach coach;

    // Количество тренировок у тренера
    private int countSession;

    public CoachCountSession(Coach coach, int countSession) {
        this.coach = coach;
        this.countSession = countSession;
    }

    public Coach getCoach() {
        return coach;
    }

    @Override
    public String toString() {
        return "Coach: " + coach + ", Sessions: " + countSession;
    }

    // countSession увеличим на один
    public void incrementCountSession() {
        countSession++;
    }

    // вернем countSession
    public int getCountSession() {
        return countSession;
    }

    @Override
    public int compareTo(CoachCountSession other) {
        // Для сортировки по убыванию меняем порядок сравнения:
        // текущий объект сравниваем с other, но возвращаем результат в обратном порядке
        return Integer.compare(other.countSession, this.countSession);
    }
}
