package ru.university.studentprogress.model;

public final class Enums {
    private Enums() {}
    public enum AttendanceStatus {
        PRESENT("Присутствовал"), LATE("Опоздал"), ABSENT("Отсутствовал"), EXCUSED("Уважительная причина");
        public final String title;
        AttendanceStatus(String title) { this.title = title; }
    }
    public enum LessonType {
        LECTURE("Лекция"), PRACTICAL("Практическое"), LAB("Лабораторное"), OTHER("Другое");
        public final String title;
        LessonType(String title) { this.title = title; }
    }
}
