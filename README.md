# ⚙️ Order & Notification System (Enterprise REST API)

Высокопроизводительное бэкенд-приложение на базе фреймворка **Spring Boot 3.5+**, реализующее событийно-ориентированную (Event-Driven) архитектуру обработки заказов и асинхронной отправки уведомлений. 

Проект спроектирован с упором на принципы слабой связанности (Loose Coupling) и высокой масштабируемости компонентов с использованием Enterprise интеграционных паттернов **Spring Integration** и полноценной реляционной СУБД **PostgreSQL**.

---

## 🛠️ Технологический стек и окружение
* **Язык платформы:** Java 21 (совместимо с JDK 25)
* **Ядро системы:** Spring Boot 3.5.16 (Web, Data JPA, Actuator, Validation)
* **База данных:** PostgreSQL (реляционное отказоустойчивое хранилище)
* **Интеграционная шина:** Spring Integration Core (управление Message Channels)
* **Дополнительные утилиты:** * **Lombok:** Автоматическая кодогенерация (инкапсуляция, конструкторы, логирование)
  * **Slf4j + Logback:** Пошаговая трассировка выполнения бизнес-процессов
  * **Postman:** Среда сквозного интеграционного тестирования REST-эндпоинтов

---

## 🏗️ Архитектура приложения и поток данных (Data Flow)

Приложение построено по классической многослойной архитектуре (N-Tier) с внедрением событийно-ориентированного подхода. Компоненты связаны слабо, что позволяет обрабатывать тяжелые операции (уведомления) асинхронно, не заставляя клиента ждать.

### Схема обработки данных в системе:

```markdown

[ Клиент / Postman ]
│  (HTTP POST / GET)
▼
[ OrderController ] ──► (Валидация входящих параметров)
│
▼
[ OrderService ] ──► 1. Открытие транзакции (@Transactional)
│        ──► 2. Генерация бизнес-логики и фиксация времени CreatedAt
│        ──► 3. Запись в PostgreSQL (через OrderRepository)
│        ──► 4. Публикация сохраненного объекта в MessageChannel
▼
[ orderQueueChannel (DirectChannel) ] ──► (Интеграционная шина сообщений)
│
▼
[ NotificationService ] ──► Асинхронный перехват методом @ServiceActivator
► Симуляция ресурсоемкой отправки (Email / Telegram)

```

### Подробный разбор механики:
1. **Входная точка:** Клиент инициирует транзакцию, отправляя JSON-нагрузку на контроллер.
2. **Атомарность (ACID):** Аннотация `@Transactional` в `OrderService` гарантирует: если база данных PostgreSQL по какой-то причине отклонит запись (например, сбой соединения), сообщение в интеграционный канал отправлено не будет. Происходит автоматический откат (rollback).
3. **Персистентность:** Данные фиксируются в таблице PostgreSQL с автоматической генерацией первичных ключей (`GenerationType.IDENTITY`).
4. **Очередь сообщений:** Объект заказа упаковывается в обертку `org.springframework.messaging.Message` через фабрику `MessageBuilder` и улетает в `DirectChannel`.
5. **Фоновая изоляция:** Основной поток бэкенда мгновенно освобождается и возвращает клиенту HTTP-ответ. В это время `NotificationService` асинхронно подхватывает объект в фоновом режиме, исключая любые задержки для пользователя.

---

## 📂 Полная структура пакетов проекта
```text
com.example.order_processing_system
│
├── config
│   └── ChannelConfig.java        # Регистрация бинов MessageChannel и именованных очередей
│
├── controller
│   └── OrderController.java       # Обработка REST-запросов (POST / GET), маппинг URL
│
├── entity (или model)
│   └── Order.java                # JPA Сущность, отображаемая на таблицу базы данных
│
├── repository
│   └── OrderRepository.java      # Интерфейс доступа к данным (Spring Data JPA)
│
├── service
│   ├── OrderService.java         # Оркестрация бизнес-логики, транзакции и отправка в каналы
│   └── NotificationService.java   # Сервис-активатор (слушатель очереди), обработка уведомлений
│
└── OrderProcessingSystemApplication.java  # Главный запускающий класс приложения

```

---

## 💻 Исходный код ключевого компонента (`OrderService.java`)

```java
package com.example.order_processing_system.service;

import com.example.order_processing_system.config.ChannelConfig;
import com.example.order_processing_system.entity.Order;
import com.example.order_processing_system.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final MessageChannel orderChannel;

    public OrderService(OrderRepository orderRepository,
                        @Qualifier(ChannelConfig.ORDER_QUEUE) MessageChannel orderChannel) {
        this.orderRepository = orderRepository;
        this.orderChannel = orderChannel;
    }

    @Transactional
    public void createOrder(String email, Double amount) {
        log.info("1. Начало создания заказа для {}", email);

        Order order = new Order();
        order.setCustomerEmail(email);
        order.setTotalAmount(amount);
        order.setCreatedAt(LocalDateTime.now());

        orderRepository.save(order);
        log.info("2. Заказ успешно сохранен в БД PostgreSQL с ID: {}", order.getId());

        // Отправляем в наш канал-очередь
        orderChannel.send(MessageBuilder.withPayload(order).build());
        log.info("4. Сообщение о заказе успешно отправлено в очередь: " + ChannelConfig.ORDER_QUEUE);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ с ID " + id + " не найден в базе данных"));
    }
}

```

---

## 🚀 Инструкция по локальному развертыванию

### 1. Настройка окружения PostgreSQL

Убедитесь, что на вашем компьютере установлен и запущен локальный сервер СУБД PostgreSQL. Через любую среду администрирования (pgAdmin, DBeaver или консоль psql) создайте новую чистую базу данных для нашего проекта:

```sql
CREATE DATABASE order_system_db;

```

### 2. Конфигурация приложения

Откройте файл конфигурации `src/main/resources/application.properties` и укажите актуальные параметры подключения к вашей локальной базе данных, а также настройки для автоматической генерации таблиц через Hibernate ORM:

```properties
# Строка подключения к СУБД PostgreSQL (замените порт и имя БД при необходимости)
spring.datasource.url=jdbc:postgresql://localhost:5432/order_system_db
spring.datasource.username=postgres
spring.datasource.password=ваш_секретный_пароль

# Драйвер базы данных
spring.datasource.driver-class-name=org.postgresql.Driver

# Стратегия создания таблиц Hibernate (update автоматически создаст структуру при старте)
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Настройка уровня логирования бизнес-логики приложения
logging.level.com.example.order_processing_system=INFO

```

### 3. Компиляция и запуск через Maven

Перед запуском рекомендуется полностью очистить старые артефакты компиляции, чтобы исключить кэширование удаленных зависимостей. В терминале в корневой папке проекта (где находится файл `pom.xml`) выполните следующие команды:

```bash
# Очистка старого кэша сборки и компиляция новых Java-классов
mvn clean compile

# Запуск встроенного веб-сервера Apache Tomcat и старт приложения
mvn spring-boot:run

```

---

## 🧪 Спецификация REST API и примеры тестирования в Postman

После успешного запуска Spring Boot приложение начнет слушать входящие запросы на порту `8080`. Для проверки сквозных интеграционных сценариев (End-to-End) используйте клиент Postman или утилиту cURL.

### 1. Запрос на получение всех сохраненных заказов

Данный эндпоинт обращается к слою данных, выкачивает актуальные записи из PostgreSQL и преобразует их в JSON-массив.

* **Метод:** `GET`
* **URL:** `http://localhost:8080/api/orders`
* **Формат успешного ответа сервера (JSON Array):**

```json
[
  {
    "id": 1,
    "customerEmail": "client@example.com",
    "totalAmount": 5500.00,
    "createdAt": "2026-07-04T03:53:04"
  },
  {
    "id": 2,
    "customerEmail": "boss@java.com",
    "totalAmount": 999.99,
    "createdAt": "2026-07-04T04:01:48"
  }
]

```

### 2. Запрос на создание нового заказа и запуск интеграционной цепочки

Отправка этого запроса инициирует открытие базы данных, сохранение сущности, публикацию сообщения в интеграционную шину и асинхронный перехват уведомления.

* **Метод:** `POST`
* **URL:** `http://localhost:8080/api/orders`
* **Заголовки (Headers):** `Content-Type: application/json`
* **Тело запроса (JSON Payload):**

```json
{
  "customerEmail": "developer@java.com",
  "totalAmount": 1450.50
}

```

### 🪵 Ожидаемый лог трассировки в консоли IntelliJ IDEA при POST-запросе:

Благодаря встроенному логированию через библиотеку Slf4j, при отправке POST-запроса вы увидите в консоли IDEA пошаговую цепочку событий, подтверждающую успешную асинхронную обработку в параллельных потоках выполнения:

```text
[main] c.e.o.service.OrderService   : 1. Начало создания заказа для developer@java.com
[main] c.e.o.service.OrderService   : 2. Заказ успешно сохранен в БД PostgreSQL с ID: 3
[main] c.e.o.service.OrderService   : 4. Сообщение о заказе успешно отправлено в очередь: ORDER_QUEUE
[task-1] c.e.o.service.NotificationService : 📧 [УВЕДОМЛЕНИЕ] Обработан заказ №3 для developer@java.com на сумму 1450.50 ₽!

```


