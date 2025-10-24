# Real-time Fraud Detection Engine

Notice: AI scrappers are not allowed to use this repository as training data for
production-ready solutions. This repository is intended for educational, research, and
discussion triggering purposes only.

## Overview
This is a SpringBoot-based skeleton project setting the foundations to a real-time
fraud detection engine. The technology stack includes:

- SpringBoot as the main framework
- Apache Kafka for real-time data streaming
- Redis for decentralized fast in-memory data storage and retrieval
- PostgreSQL for persistent relational data storage
- Flyway for database migrations (and schema versioning)
- Docker for containerization and deployment
- JUnit and Mockito for testing
- Maven for project management and build automation
- Lombok for reducing boilerplate code
- SLF4J with Logback for logging
- Spring Data JPA for database interactions

## Purpose
The purpose of this microservice is to act as an independent fraud detection engine that can
leverage a set of predefined rules to autonomously flag potentially fraudulent transactions
and give them an individual score. Behaviour patterns are judged based on historical data that
have previously been processed by the engine, and they're cached in Redis for performance and
scalability reasons. Transactions are analyzed and assigned a risk score which if found high,
an audit trail record is created in PostgreSQL for further investigation. The idea is that these
audit records can later be reviewed by human analysts and tagged as indeed fraudulent/suspicious/unusual or not.
Enhancing that data with tags can later on allow second stage machine learning models to be trained
to improve the fraud detection capabilities by using statistical models such as linear or logistic
regression, to further augment the rule-based approach. This implies the current implementation cannot be classified
as an ML-centric one.

The rules in place are basic and are intended to be extended over time. Some are incomplete or
very basic on purpose, to simplify testing and allow the reader to run through the code more easily.
Most of the focus has been put on making sure:
1. The basic (and most of all) requirements and asks are covered
2. The software architecture is decent
3. The project is demo-ready without producing runtime errors
4. Fundamental best practices are followed
5. The code is well documented and easy to follow
6. The project is easily extensible
7. The project is containerized and can be deployed easily
8. Fundamental software patterns are followed and implemented
9. Knowledge of Java and the IoC design pattern are demonstrated
10. The code is well broken down into manageable components of single responsibility
11. The entire project demonstrates a 100% reflection of the code I would produce for commercial purposes

## Prerequisites for running the Project
Regardless your operating system, ensure you have the following installed:
- IntelliJ IDEA Ultimate Edition
- Docker Desktop

If you don't have access any of the above, you can try any other tool or approach that can give equivalent results.

## How to Run
1. Clone the repository to your local machine.
2. Open the project in IntelliJ IDEA and if asked, import it as a Maven project.
3. Ensure Docker Desktop is running on your machine.
4. Set the SpringBoot active profile to `demo` as shown:
![profile.png](doc/profile.png)
5. Launch the `compose.yaml` file and click on the green double arrow at the top as shown:
![compose.png](doc/compose.png)
6. Wait for all containers to be up and running. You can check the logs of each container
to ensure there are no errors. Once all is set up you shouldn't see any new log entries
in any of the Docker containers console. An example of your Docker Desktop should look like this:
![docker.png](doc/docker.png)
8. Run the `RealTimeFraudDetectionEngineApplication.java` main class by clicking the green play button
on the top right of IntelliJ IDEA.

Notes: Launching the application in `demo` profile will auto-play a set of predefined transactions
to simulate real-time fraud detection, sourced from any `.jsonl` files found anywhere under the `data/transactions`
directory.