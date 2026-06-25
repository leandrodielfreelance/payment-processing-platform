# AWS Architecture Diagram

```
[Internet]
    │
    ▼
[Load Balancer (ALB)]
    │
    ├───────────────┐
    ▼               ▼
[EC2 Order]    [EC2 Payment]    [EC2 Notification]
    │               │               │
    └───────────────┴───────────────┘
                    │
                    ▼
            [RDS PostgreSQL]
                    │
                    ▼
            [S3 (logs + backups)]
                    │
                    ▼
            [MSK (Kafka) / Self-managed Kafka]
```

*"To deploy this system in AWS, I would use a load balancer to distribute traffic across three EC2 instances, one for each service. The database would be hosted on RDS PostgreSQL, shared between Order and Payment services. Kafka could run on MSK or as a self-managed cluster on EC2. Logs and backups would be stored on S3."*
