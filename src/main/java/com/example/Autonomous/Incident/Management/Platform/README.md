# ⚡ Autonomous Incident Management Platform (AIMP)

> Production-grade AI-powered incident management platform built with Spring Boot, Apache Kafka, Google Gemini AI, and React.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-7.6.0-black)
![React](https://img.shields.io/badge/React-18-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📌 Overview

AIMP is a fully autonomous incident management system that automatically:
- Ingests alerts from any monitoring tool (Prometheus, Datadog, Grafana)
- Deduplicates alerts using SHA-256 fingerprinting
- Auto-creates incidents from firing alerts
- Correlates related alerts to detect storms and cascades
- Performs AI-powered Root Cause Analysis using Google Gemini
- Sends real-time Slack notifications
- Auto-escalates unacknowledged CRITICAL incidents

---

## 🏗️ Architecture
![Architecture](img.png)