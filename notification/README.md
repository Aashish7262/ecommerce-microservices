# Section 22 - Kafka order notifications

1. Start Kafka at localhost:9092 (or set KAFKA_BROKERS in both services). For the existing local containers start zookeeper, then kafka. The project Compose file still includes the older RabbitMQ service, which is optional for this flow.
2. Reload Maven in order and notification. Rebuild and restart Config Server and check http://localhost:8888/order-service/default for order-created. Run Eureka, databases, User and Product as usual.
3. Start NotificationApplication and OrderApplication. Notification logs messages without opening an HTTP port.
4. In Postman send POST http://localhost:8083/api/cart with header X-User-ID set to a real user ID and JSON body `{"productId":1,"quantity":1}` using an in-stock product.
5. Send POST http://localhost:8083/api/orders with the same header and no body. Expect 201. Match the returned ID to the Notification console. An empty cart returns 400 and produces no event.
6. Check the notification-group offsets with docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group notification-group. To test catch-up, stop Notification, create a second order and restart Notification. Lag should return to zero.

After commit, StreamBridge sends createOrder-out-0 to order-created as JSON. The Kafka producer waits for acknowledgement. The orderCreated-in-0 binding converts JSON into the local event record. A failed publication is logged without rolling back checkout or scheduling replay. Existing RabbitMQ messages are not migrated.
