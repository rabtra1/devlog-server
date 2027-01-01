# devlog-server
Серверная часть системы DevLog. Включает API и Telegram-бота в качестве UI

## Ссылки
- [DevLog](https://github.com/rabtra1/DevLog) — клиентская часть системы DevLog

## Стек технологий
- Java 21
- Spring Boot
- Spring Data JPA
- Spring MVC
- Lombok
- Jackson
- Redis
- PostgreSQL
- Telegram Bots Spring Boot Starter

## Возможности
- Регистрация проекта
- Уникальный токен проекта
- Регистрация тимлида/разработчика
- Генерация отчётов с помощью ИИ
- Подтверждение тимлидом вступления разработчика в проект по уникальному токену
- Управление проектом со стороны тимлида

## Дорожная карта
- [x] Общие модели и DTO
- [x] REST API
- [x] Интеграция с Redis
- [x] Интеграция с AI (Gemini/GigaChat)
- [x] Профиль тимлида в Telegram
- [x] Профиль разработчика в Telegram
- [ ] Связка CLI-утилиты с API
- [ ] Ежедневное уведомление тимлиду о количестве собранных отчётов
- [ ] Чат с ИИ для тимлида, в котором можно задать вопрос об отчетах (например: "Что сделал Михаил за месяц?") 

## Быстрый старт
1. Поднять PostgreSQL и Redis
2. `mvn clean install`
3. Запустить API: `mvn -pl devlog-api spring-boot:run`
4. Запустить Telegram-бота: `mvn -pl devlog-telegram spring-boot:run`
