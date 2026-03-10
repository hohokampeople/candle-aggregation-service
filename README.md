# Candle Aggregation Service

[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9-red.svg)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-blue.svg)](https://www.docker.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue.svg)](https://www.postgresql.org/)

A Spring Boot service designed to aggregate financial instrument data (like trades) into candlestick (OHLCV) data for various time intervals. This is commonly used for generating data for financial charts.

## Table of Contents

- [Features](#features)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#prerequisites)
- [How to Run](#-how-to-run)
    - [Using Docker (Recommended)](#using-docker-recommended)
    - [Locally with Maven](#locally-with-maven)
- [API Documentation](#-api-documentation)
    - [Get Candlestick History](#get-candlestick-history)
- [Configuration](#-configuration)

## Features

*   Aggregates data into time-based candlesticks (1s, 1m, 1h, etc.).
*   Provides a historical data endpoint.
*   Containerized for easy setup and deployment.

## 🛠️ Tech Stack

*   **Java 21**: Core programming language.
*   **Spring Boot 3**: Application framework.
*   **Maven**: Dependency management and build tool.
*   **PostgreSQL**: Relational database for storing candle data.
*   **Docker & Docker Compose**: Containerization and orchestration for development and deployment.

## Prerequisites

Before you begin, ensure you have the following installed on your system:

*   [Java 21 (or newer)](https://www.oracle.com/java/technologies/downloads/)
*   [Apache Maven](https://maven.apache.org/install.html)
*   [Docker](https://docs.docker.com/get-docker/)
*   [Docker Compose](https://docs.docker.com/compose/install/)

## 🚀 How to Run

### Using Docker (Recommended)

This is the simplest way to get the service and its database up and running.

1.  **Clone the repository:**
     
    ```bash
    https://github.com/hohokampeople/candle-aggregation-service.git

2.  **Build and start the services:**
    This command will build the Java application's Docker image and start both the app and db services defined in docker-compose.yml.

    ```bash
    docker compose up --build or docker compose up --build -d

### Accessing the History API

You can retrieve historical candlestick data using the following endpoint:

```bash
http://localhost:8080/history?symbol=BTC-USD&interval=1s&from=1673137247120&to=1873137247920
