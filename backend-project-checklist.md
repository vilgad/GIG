# Backend Project Checklist (Fresher ke liye)

Sab kuch ek project mein daalna zaroori nahi. **Must-have** pehle pakdo, **Stand-out** baad mein add karo. Jo bhi add karo, interview mein uska "kyun" aur "kya toot sakta hai" explain kar sako.

---

## 1. Problem aur Scope

- [ ] Clear problem statement (kaun use karega, kyun)
- [ ] Chhota, focused scope: 3-4 core features achhe se, 15 adhoore nahi
- [ ] Functional aur non-functional requirements (kitne users, kitni speed)

## 2. API Design (Must-have)

- [ ] RESTful endpoints, sahi HTTP methods aur status codes
- [ ] Consistent request/response format aur error format
- [ ] Pagination, filtering, sorting
- [ ] API versioning (`/api/v1/`)
- [ ] Swagger / OpenAPI documentation
- [ ] Idempotency (payments ya orders jaise endpoints mein)

## 3. Database (Must-have)

- [ ] Sahi schema design aur normalization, ER diagram ke saath
- [ ] Relationships, constraints, foreign keys
- [ ] Indexes, aur ye samajh ki kahan kyun lagaye
- [ ] Migrations (Flyway, Alembic, Prisma, etc.)
- [ ] Transactions, jahan consistency chahiye
- [ ] Seed data
- [ ] *Stand-out:* N+1 query problem pehchaan ke fix karna, `EXPLAIN` se query optimize karna

## 4. Authentication aur Authorization (Must-have)

- [ ] Signup / login, password hashing (bcrypt / argon2)
- [ ] JWT ya session, aur refresh token flow
- [ ] Role-based access control (admin / user)
- [ ] *Stand-out:* OAuth login, per-user rate limiting

## 5. Validation aur Error Handling (Must-have)

- [ ] Har endpoint pe input validation
- [ ] Global error handler
- [ ] Meaningful error messages (internal details leak nahi)
- [ ] Edge cases handle: duplicate, missing data, invalid input

## 6. Security (Must-have basics)

- [ ] SQL injection, XSS, CSRF se bachaav
- [ ] Secrets `.env` mein, kabhi repo mein nahi
- [ ] CORS sahi configure
- [ ] Rate limiting aur throttling
- [ ] HTTPS, security headers
- [ ] Dependency vulnerability check

## 7. Testing (Must-have)

- [ ] Unit tests (business logic)
- [ ] Integration tests (API + DB)
- [ ] Test coverage report
- [ ] *Stand-out:* Load testing (k6, Locust), result README mein

## 8. Code Structure (Must-have)

- [ ] Layered architecture: controller, service, repository
- [ ] Separation of concerns, clean naming
- [ ] Config management (dev / test / prod)
- [ ] Dependency injection (jahan framework support kare)
- [ ] Linting aur formatting

## 9. Performance aur Scalability (Stand-out)

- [ ] Caching (Redis) aur cache invalidation ka reason
- [ ] Background jobs / queues (Celery, BullMQ, RabbitMQ, Kafka basics) email, reports jaise kaam ke liye
- [ ] Connection pooling
- [ ] Async processing jahan zaroori ho
- [ ] Bhaari data ke liye pagination ya streaming

## 10. Observability (Stand-out)

- [ ] Structured logging
- [ ] Health check endpoint
- [ ] Metrics (Prometheus / Grafana)
- [ ] Error tracking (Sentry)
- [ ] Request ID tracing

## 11. DevOps aur Deployment (Must-have: deployed hona)

### Docker
- [ ] `Dockerfile` jo app build kare (multi-stage build ho to better)
- [ ] `docker-compose.yml` jisme app, database aur Redis (agar use kar rahe ho) ek command se chal jaye
- [ ] README mein `docker compose up` likha ho, taaki koi bhi project 2 minute mein chala sake

### CI/CD
- [ ] GitHub Actions pipeline: har push / PR pe automatic lint, test, build
- [ ] Test fail ho to merge na ho
- [ ] *Stand-out:* main branch pe merge hone par automatic deploy

### Cloud
- [ ] App live deployed (Render, Railway, Fly.io ya AWS EC2) managed database ke saath
- [ ] Environment-based config
- [ ] *Stand-out:* AWS basics ki samajh (EC2, RDS, S3, IAM). Sab use karna zaroori nahi, par jo use karo uska reason bata sako

> Fresher ke liye Kubernetes, Terraform ya multi-cloud overkill hai. Docker + GitHub Actions + ek jagah live deployment kaafi hai.
>
> Baad mein add kar sakte ho: secrets manager, staging aur production environment, basic monitoring (health check + logs).

## 12. Documentation (Must-have)

- [ ] README: problem, features, tech stack, setup steps, API examples
- [ ] Architecture diagram
- [ ] ER diagram
- [ ] **Design decisions section:** "Maine ye kyun chuna, aur kya trade-off tha"
- [ ] Known limitations aur future improvements (honesty dikhata hai)

## 13. Git Hygiene (Must-have)

- [ ] Meaningful commit messages
- [ ] Branches aur pull requests, chhote ho to bhi
- [ ] Sahi `.gitignore`, no secrets

## 14. Agar AI use karo (Optional)

- [ ] Output validation aur fallback
- [ ] Eval set jo accuracy dikhaye
- [ ] Cost aur latency handling

---

## Priority: Minimum Viable Set

Agar time kam hai to ye pakdo:

**API design + DB design + Auth + Validation + Tests + Docker + Deployment + README (design decisions ke saath)**

Baaki cheezein dheere add karo.

## Sabse bada filter: Ownership

Project ke har hisse ko explain kar sako, usme bug dhoondh sako, aur live naya feature add kar sako. AI se likhwaya code theek hai, bas use samajhna zaroori hai. Jo project tum explain nahi kar sakte, wo interview mein nuksan karta hai.
