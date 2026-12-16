# Changelog

All notable changes to this project will be documented in this file.

## [1.2.0]

### Added
- Event-driven architecture with Apache Kafka for URL access tracking
  - `UrlAccessEvent` domain event
  - `UrlAccessProducer` publishes access events asynchronously (fire-and-forget)
  - `UrlAccessConsumer` consumes events and persists to database
  - `KafkaTopicConfig` with programmatic topic creation (`url-access-events`)
  - Retry mechanism with `@RetryableTopic` (3 attempts, exponential backoff)
  - Dead Letter Topic (DLT) for failed messages
- URL cache with Caffeine (in-memory, 500 entries, 10min TTL)
- Rate limiting with Bucket4j
- Logging setup with Logback rolling file policy

### Changed
- URL redirect flow is now asynchronous: access tracking no longer blocks the HTTP redirect response
- `UrlService` decoupled from `UrlAccessService` — now publishes events via `UrlAccessProducer`

## [1.1.2] - 2026

### Added
- Logging setup in project

## [1.1.1] - 2026

### Added
- Initial release with URL shortening, JWT auth, RBAC, and GeoIP analytics
