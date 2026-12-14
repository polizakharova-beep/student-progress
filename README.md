# Учёт успеваемости студентов

**Курсовая работа · Java 25 · Spring Boot 4 · SQLite**

Локальный электронный журнал для преподавателя. В нём можно вести списки групп, отмечать посещаемость занятий и защиты практических работ, а затем смотреть статистику по дисциплине.

### Как устроена работа с журналом

| Шаг | Действие |
| --- | --- |
| 1. Подготовить группу | Добавить студентов вручную или загрузить [пример CSV](examples/students.csv). |
| 2. Заполнить журнал | Назначить дисциплину группе, создать занятие и отметить присутствующих. |
| 3. Учесть практику | Создать практическую работу и отметить дату защиты каждого студента. |
| 4. Подвести итоги | Сравнить посещаемость и долю защищённых работ по студентам и группе. |

**[Разбор проекта для защиты](final.md)** · [Исходный код](src/main/java/ru/university/studentprogress) · [Схема базы](src/main/resources/schema.sql) · [Интеграционный тест](src/test/java/ru/university/studentprogress/AcademicFlowTest.java)

## Запуск

Требуется JDK 25. Maven загружается автоматически Maven Wrapper:

```powershell
$env:JAVA_HOME="путь-к-jdk-25"
.\mvnw.cmd clean test
.\mvnw.cmd clean package
java -jar target/student-progress-0.0.1-SNAPSHOT.jar
```

Откройте `http://localhost:8080`. База по умолчанию: `./data/student-progress.db`. Путь можно заменить переменной `APP_DATABASE_PATH`.

## CSV

Формат UTF-8 с разделителем `;`: `group_code;record_book_number;last_name;first_name;middle_name`. Группы должны быть созданы заранее. Пример находится в `examples/students.csv`.

## EXE

Для Windows используйте полноценный JDK 25 и PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-25.0.5.1"
powershell -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -Type app-image
```

Команда создаёт `target/windows/StudentProgress/StudentProgress.exe` со встроенным runtime и пользовательской БД в `%LOCALAPPDATA%\StudentProgress`. Для установочного `.exe` нужен WiX Toolset в `PATH`, затем повторите команду с `-Type exe`; результатом будет `target/windows/StudentProgress-1.0.exe`.

Описание модулей и подготовка к защите: `final.md`.
