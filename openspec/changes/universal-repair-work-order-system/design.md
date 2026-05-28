## Context

This is a greenfield project to build a universal repair work order management system for enterprises, schools, hospitals, and industrial facilities. The system replaces scattered phone/WeChat-based repair requests with a unified electronic workflow. The target is lightweight deployment with source code sales, private deployment, and OEM branding as the business model. No existing codebase to integrate with.

Key constraints:
- Must use Spring Boot + MyBatis Plus for backend
- Must use Vue for PC admin console
- Must use native WeChat mini programs (not uni-app or other frameworks) for both reporter and repairer apps
- UI must be commercial-grade quality for direct customer delivery
- Must support offline operation for maintenance personnel in weak network areas
- Must be easily customizable for different organizations (fault categories, area structures, workflows)

## Goals / Non-Goals

**Goals:**
- Build complete three-tier system: backend API + PC admin console + two mini programs
- Implement full work order lifecycle from creation to acceptance with audit trail
- Support both manual and intelligent dispatch with configurable rules
- Provide comprehensive statistics and reporting for management decision-making
- Ensure system security with authentication, authorization, and audit logging
- Support WeChat notification integration
- Enable offline operation for maintenance personnel
- Make system highly configurable without code changes (categories, areas, workflows)

**Non-Goals:**
- Integration with existing ERP/OA systems (provide APIs for future integration)
- Mobile apps for iOS/Android (WeChat mini programs only)
- Real-time video communication or AR-based remote assistance
- IoT device integration in initial version (API reserved for future)
- Multi-tenant SaaS architecture (each deployment is independent)
- Internationalization (Chinese only in initial version)

## Decisions

### Decision 1: Monolithic backend architecture
**Choice:** Single Spring Boot application with modular package structure
**Rationale:** 
- Target customers are small to medium organizations with simple deployment requirements
- Monolithic architecture reduces deployment complexity and operational overhead
- Easier for customers to understand and maintain source code
- Can be refactored to microservices later if needed
**Alternatives considered:**
- Microservices: Rejected due to increased deployment complexity and overkill for target scale
- Serverless: Rejected due to vendor lock-in and customer preference for on-premise deployment

### Decision 2: Database choice
**Choice:** MySQL 5.7+ as primary database
**Rationale:**
- Widely adopted and familiar to most customers' IT teams
- Excellent tooling and community support
- Sufficient performance for target workload (thousands of work orders per month)
- Easy backup and migration
**Alternatives considered:**
- PostgreSQL: Better features but less familiar to target customers
- MongoDB: Rejected due to lack of ACID guarantees for work order transactions

### Decision 3: File storage strategy
**Choice:** Local file system storage with configurable path, optional OSS integration via configuration
**Rationale:**
- Simplifies initial deployment (no external dependencies)
- Reduces cost for small deployments
- Provides OSS integration option for customers with existing cloud infrastructure
**Alternatives considered:**
- Mandatory OSS: Rejected due to added cost and complexity for small customers
- Database BLOB storage: Rejected due to performance and backup concerns

### Decision 4: Authentication approach
**Choice:** 
- PC admin: JWT-based authentication with username/password
- Mini programs: WeChat OAuth with user binding to internal accounts
**Rationale:**
- JWT is stateless and scales well
- WeChat OAuth provides seamless mini program experience
- User binding allows unified permission management
**Alternatives considered:**
- Session-based auth: Rejected due to scalability concerns
- Third-party SSO: Rejected as overkill for target customers

### Decision 5: Real-time notification architecture
**Choice:** Polling-based for mini programs, WebSocket optional for PC admin
**Rationale:**
- WeChat mini programs have limitations on persistent connections
- Polling is simpler and more reliable for mobile scenarios
- Most notifications are not time-critical (acceptable 30-60s delay)
**Alternatives considered:**
- WebSocket for all: Rejected due to mini program limitations and complexity
- Server-sent events: Rejected due to browser compatibility concerns

### Decision 6: Offline support strategy
**Choice:** Local storage caching with background sync when online
**Rationale:**
- Maintenance personnel often work in basements, parking lots with poor connectivity
- Critical for user experience and adoption
- WeChat mini program provides sufficient local storage APIs
**Implementation:**
- Cache work order details locally when viewed
- Queue status updates and photos in local storage when offline
- Auto-sync when connection restored with conflict resolution

### Decision 7: Intelligent dispatch algorithm
**Choice:** Rule-based dispatch with configurable weights (area, workload, availability)
**Rationale:**
- Transparent and explainable to customers
- Easy to customize per customer requirements
- Sufficient for target use cases
**Alternatives considered:**
- ML-based dispatch: Rejected as overkill and requires training data
- Round-robin only: Too simplistic for real-world scenarios

### Decision 8: Report generation approach
**Choice:** Backend generates Excel/PDF using Apache POI and iText libraries
**Rationale:**
- No external service dependencies
- Full control over report formatting
- Works in air-gapped environments
**Alternatives considered:**
- Frontend-based export: Limited formatting capabilities
- Third-party reporting service: Added cost and external dependency

### Decision 9: Mini program UI framework
**Choice:** Native WeChat mini program components with custom component library
**Rationale:**
- Best performance and user experience
- Full access to WeChat APIs
- Easier to maintain and debug
- Meets requirement for native mini program development
**Alternatives considered:**
- Uni-app/Taro: Rejected per project requirements
- Component libraries (Vant Weapp): Will use selectively for complex components

### Decision 10: Data model versioning
**Choice:** Flyway for database migration management
**Rationale:**
- Version control for database schema
- Repeatable deployments
- Easy rollback capability
**Alternatives considered:**
- Manual SQL scripts: Error-prone and hard to track
- Liquibase: More complex than needed

## Risks / Trade-offs

### Risk: WeChat mini program size limit (2MB main package)
**Mitigation:** 
- Use subpackages for different modules
- Lazy load images and resources
- Optimize and compress all assets

### Risk: Offline sync conflicts
**Mitigation:**
- Last-write-wins for status updates (acceptable for this domain)
- Server timestamp as source of truth
- Display sync status clearly to users

### Risk: File storage growth
**Mitigation:**
- Implement configurable retention policy
- Provide archive/cleanup tools
- Document storage requirements in deployment guide

### Risk: WeChat notification rate limits
**Mitigation:**
- Batch notifications where possible
- Implement retry with exponential backoff
- Fall back to in-app notifications
- Document WeChat subscription message requirements

### Risk: Customization complexity
**Mitigation:**
- Provide comprehensive admin UI for configuration
- Document common customization scenarios
- Include example configurations for different industries

### Risk: Performance with large work order volume
**Mitigation:**
- Implement pagination for all list views
- Add database indexes on common query fields
- Provide data archiving functionality
- Document performance tuning guidelines

### Trade-off: Monolithic vs Microservices
**Chosen:** Monolithic for simplicity
**Cost:** May need refactoring if customer requirements grow significantly
**Benefit:** Much simpler deployment and maintenance for target customers

### Trade-off: Native mini programs vs Cross-platform
**Chosen:** Native for best UX and per requirements
**Cost:** Separate codebases for reporter and repairer apps
**Benefit:** Optimal performance and full WeChat API access

### Trade-off: Local file storage vs Cloud storage
**Chosen:** Local with optional cloud
**Cost:** Customers must manage storage capacity
**Benefit:** Lower cost and simpler deployment for small customers

## Migration Plan

N/A - This is a new system with no migration from existing systems.

Deployment steps:
1. Provision MySQL database and create schema using Flyway migrations
2. Deploy Spring Boot backend application
3. Deploy Vue admin console (static files to web server)
4. Configure WeChat mini program AppID and secrets
5. Upload mini programs to WeChat for review and release
6. Initialize system with admin account
7. Configure organization structure, fault categories, and areas
8. Import user accounts or enable self-registration

Rollback strategy:
- Database: Flyway supports rollback to previous version
- Backend: Redeploy previous JAR version
- Frontend: Redeploy previous static files
- Mini programs: WeChat supports version rollback in admin console

## Open Questions

1. **WeChat subscription message templates**: Need to confirm which templates are available and approval process
2. **Intelligent dispatch weights**: Should we provide industry-specific presets or require full customization?
3. **Data retention policy**: What default retention period should we recommend for completed work orders?
4. **Evaluation anonymity**: Should evaluations be fully anonymous or visible to administrators?
5. **Multi-organization support**: Should single deployment support multiple independent organizations or one org per deployment?

**Resolution approach:** These will be clarified during implementation based on common customer requirements and WeChat platform capabilities.
