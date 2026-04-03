package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private HashMap<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable;

    public Timetable() {
        this.timetable = new HashMap<>();
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        //сохраняем занятие в расписании
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        //День
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);
        if (daySchedule == null) {
            daySchedule = new TreeMap<>();
            timetable.put(day, daySchedule);
        }

        //Время
        List<TrainingSession> sessionsAtTime = daySchedule.get(time);
        if (sessionsAtTime == null) {
            sessionsAtTime = new ArrayList<>();
            daySchedule.put(time, sessionsAtTime);
        }

        //Тренировку в список
        sessionsAtTime.add(trainingSession);
    }

    //Отсортированные (время/тренировка) за конкретный день недели
    public TreeMap<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);
        if (daySchedule == null) {
            // Возвращаем пустую карту вместо null
            return new TreeMap<>();
        }
        return daySchedule;
    }

    //TimeOfDay уже с переопределенным compareTo, возвращаем конкретные тренировки (может быть два вида в одно время) по дню и по времени
    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);
        if (daySchedule == null) {
            return null; // День отсутствует — возвращаем null
        }

        // Затем получаем список занятий для времени
        return daySchedule.get(timeOfDay);
    }

    public TreeMap<Coach, Integer> getCountByCoaches(){
        // На вход - недельное расписание тренировок. На выход отсортированная по убыванию TreeMap'а (Тренер - количество тренировок)
        // В Coach не влезаем, на сложность метода не смотрим. Можно прям на месте рассматривать недельное расписание
        // И заполнять TreeMap, автоматом сортируя по значению.
        // Берем ArrayList, обходим все тренки, закидываем тренеров в ArrayList. Потом суммируем количества каждого.

        ArrayList<Coach> coachStack = new ArrayList<>();
        for (TreeMap<TimeOfDay, List<TrainingSession>> timeSlots : timetable.values()) {
            for (List<TrainingSession> sessions : timeSlots.values()) {
                for (TrainingSession session : sessions) {
                    // Просто тренеров добавляем в список
                    coachStack.add(session.getCoach());
                }
            }
        }

        // Подсчитаем сумму каждого Coach
        Map<Coach, Integer> frequencyMap = new HashMap<>();
        for (Coach item : coachStack) {
            frequencyMap.put(item, frequencyMap.getOrDefault(item, 0) + 1);
        }

        // TreeMap отсортированная по убыванию
        TreeMap<Coach, Integer> sortedCountByCoaches = new TreeMap<>(
                (key1, key2) -> {
                    int freq1 = frequencyMap.get(key1);
                    int freq2 = frequencyMap.get(key2);

                    // Сортировка по убыванию
                    // По ФИО они всегда уникальны, сортировать не придется -> UPD. Кладет Тест 8. придется добавить проверку

                    int freqComparison = Integer.compare(freq2, freq1);
                    if (freqComparison != 0) {
                        return freqComparison;
                    }
                    // Если частоты равны, используем строковое представление для различения тренеров
                    // Это гарантирует, что равные по частоте тренеры не будут считаться одним ключом
                    String coach1Str = key1.toString();
                    String coach2Str = key2.toString();
                    return coach1Str.compareTo(coach2Str);
                }
        );

        sortedCountByCoaches.putAll(frequencyMap);
        return sortedCountByCoaches;
    }
}
