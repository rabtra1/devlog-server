# devlog-server
The server part of the DevLog system. Includes API and Telegram Bot as UI

## Links
* [DevLog](https://github.com/rabtra1/DevLog) - The client part of the DevLog system

## Tech stack
* Java 21
* Spring Boot
* Spring Data JPA
* Spring MVC
* Lombok
* Jackson
* Redis
* PostgreSQL
* Telegram Bots Spring Boot Starter
* Google Gen AI lib

## Features
* Project registration
* Project's unique token
* Teamlead/Developer registration
* AI-powered report generation
* Approval by the teamleader of the developer's entry into the project using a unique token
* Notification of the teamleader about a new report from the developer
* an AI-powered chat with teamleader so teamlead can ask any question to the AI about project or project members and the AI will answer it. The question can be like "Hey, what has Max done today?" or "Can you tell me who works bad and who works good?" and any other questions.

## Roadmap
- [x] Common models and DTOs
- [X] REST API
- [X] Redis integration
- [X] Teamlead telegram profile
- [ ] Developer telegram profile

## Quick Start
It has not finished yet, but you can start chatting with the bot if it's running: @devlog_project_bot
