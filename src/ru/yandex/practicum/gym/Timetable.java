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

    public List<CoachCountSession> getCountByCoaches() { // +пробел для CheckStyle

        Map<Coach, CoachCountSession> coachMap = new HashMap<>();
        for (TreeMap<TimeOfDay, List<TrainingSession>> timeSlots : timetable.values()) {
            for (List<TrainingSession> sessions : timeSlots.values()) {
                for (TrainingSession session : sessions) {

                    Coach coach = session.getCoach();

                    // Если тренер уже есть в coachMap — увеличиваем счётчик
                    if (coachMap.containsKey(coach)) {
                        coachMap.get(coach).incrementCountSession();
                    } else {
                        // Если тренера нет — создаём новый объект с countSession = 1
                        coachMap.put(coach, new CoachCountSession(coach, 1));
                    }
                }
            }
        }

        List<CoachCountSession> coachCountSortedList = new ArrayList<>(coachMap.values());

        // Сортируем по убыванию countSession
        Collections.sort(coachCountSortedList);

        return coachCountSortedList;
    }
}
