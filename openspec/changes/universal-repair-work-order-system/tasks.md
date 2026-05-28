## 1. Project Setup and Infrastructure

- [ ] 1.1 Initialize Spring Boot project with Maven/Gradle, configure dependencies (MyBatis Plus, MySQL driver, JWT, validation, etc.)
- [ ] 1.2 Configure application.yml with database connection, file upload settings, JWT secret
- [ ] 1.3 Set up Flyway for database migration management
- [ ] 1.4 Create initial database schema migration scripts for all core tables
- [ ] 1.5 Set up project package structure (controller, service, mapper, entity, dto, vo, config, util)
- [ ] 1.6 Configure CORS for frontend access
- [ ] 1.7 Set up global exception handler and unified response wrapper
- [ ] 1.8 Configure file upload settings (local storage path, size limits, allowed types)

## 2. Database Design and Entity Models

- [ ] 2.1 Create entity classes for user, role, permission, department
- [ ] 2.2 Create entity classes for fault category, area (building, floor, room)
- [ ] 2.3 Create entity classes for work order, work order status history, work order attachment
- [ ] 2.4 Create entity classes for dispatch record, maintenance team
- [ ] 2.5 Create entity classes for acceptance record, evaluation
- [ ] 2.6 Create entity classes for notification, notification template
- [ ] 2.7 Create entity classes for login log, operation log
- [ ] 2.8 Create entity classes for system configuration, backup record
- [ ] 2.9 Create MyBatis Plus mapper interfaces for all entities
- [ ] 2.10 Add database indexes for common query fields (work order status, creation time, area, category, assigned user)

## 3. Authentication and Authorization

- [ ] 3.1 Implement JWT token generation and validation utilities
- [ ] 3.2 Create authentication filter/interceptor for token validation
- [ ] 3.3 Implement admin login API (username/password)
- [ ] 3.4 Implement WeChat OAuth integration for mini program login
- [ ] 3.5 Implement user-role-permission RBAC model
- [ ] 3.6 Create permission annotation and AOP interceptor
- [ ] 3.7 Implement login audit logging
- [ ] 3.8 Implement account lockout after failed login attempts
- [ ] 3.9 Implement session management and timeout handling

## 4. Organization Management Module

- [ ] 4.1 Implement department CRUD APIs (create, update, delete, query tree)
- [ ] 4.2 Implement user management APIs (create, update, deactivate, query, transfer department)
- [ ] 4.3 Implement maintenance team management APIs (create, update, delete, add/remove members)
- [ ] 4.4 Implement role management APIs (create, update, delete, assign permissions)
- [ ] 4.5 Implement permission management APIs (query permission tree, assign to role)
- [ ] 4.6 Add validation for department deletion (check for sub-departments and assigned users)
- [ ] 4.7 Add validation for user deactivation (check for active work orders)

## 5. Fault Category Management Module

- [ ] 5.1 Implement fault category CRUD APIs (create, update, delete, query tree)
- [ ] 5.2 Implement category sorting and reordering APIs
- [ ] 5.3 Implement category enable/disable APIs
- [ ] 5.4 Create predefined category templates for common scenarios (office, school, hospital)
- [ ] 5.5 Implement template application API
- [ ] 5.6 Add validation for category deletion (check for subcategories and work orders)

## 6. Area Management Module

- [ ] 6.1 Implement area hierarchy CRUD APIs (building, floor, room, public area)
- [ ] 6.2 Implement area information management (contact person, notes)
- [ ] 6.3 Implement area search and filtering APIs
- [ ] 6.4 Implement area enable/disable APIs
- [ ] 6.5 Add validation for area deletion (check for sub-areas and work orders)

## 7. Work Order Management Module

- [ ] 7.1 Implement work order creation API with file upload support
- [ ] 7.2 Implement work order lifecycle state machine (pending→dispatched→in progress→pending acceptance→completed→closed)
- [ ] 7.3 Implement work order query APIs with pagination and multi-criteria filtering
- [ ] 7.4 Implement work order detail query API with full history
- [ ] 7.5 Implement work order modification API (before dispatch only)
- [ ] 7.6 Implement work order cancellation API
- [ ] 7.7 Implement work order comment API
- [ ] 7.8 Implement work order timeout tracking and highlighting
- [ ] 7.9 Implement work order export API (Excel format)
- [ ] 7.10 Create scheduled task for timeout detection and alerts

## 8. Dispatch Management Module

- [ ] 8.1 Implement manual dispatch API (assign to individual or team)
- [ ] 8.2 Implement intelligent dispatch algorithm (area-based, workload-based, availability-based)
- [ ] 8.3 Implement dispatch reassignment API with history tracking
- [ ] 8.4 Implement work order suspension and resumption APIs
- [ ] 8.5 Implement work order closure API (admin only)
- [ ] 8.6 Implement batch dispatch API
- [ ] 8.7 Implement dispatch history query API
- [ ] 8.8 Create scheduled task for undispatched work order alerts

## 9. Repair Execution Module

- [ ] 9.1 Implement work order acceptance/rejection API for maintenance personnel
- [ ] 9.2 Implement start repair API
- [ ] 9.3 Implement progress update API (add notes and photos)
- [ ] 9.4 Implement complete repair API
- [ ] 9.5 Implement support request API
- [ ] 9.6 Implement personal work order list query API
- [ ] 9.7 Implement repair time tracking (auto-calculate duration)
- [ ] 9.8 Implement maintenance personnel availability status API

## 10. Acceptance and Evaluation Module

- [ ] 10.1 Implement acceptance API (accept/reject by reporter or admin)
- [ ] 10.2 Implement automatic acceptance scheduled task
- [ ] 10.3 Implement evaluation submission API (rating and comments)
- [ ] 10.4 Implement evaluation query APIs
- [ ] 10.5 Implement evaluation statistics aggregation (personnel and team averages)
- [ ] 10.6 Implement anonymous evaluation support
- [ ] 10.7 Create scheduled task for evaluation reminders

## 11. Data Statistics and Reporting Module

- [ ] 11.1 Implement dashboard statistics API (total, pending, in-progress, completed, avg time, satisfaction)
- [ ] 11.2 Implement fault category analysis API (distribution, trends)
- [ ] 11.3 Implement area analysis API (ranking, heat map data)
- [ ] 11.4 Implement personnel workload statistics API
- [ ] 11.5 Implement time-based analysis API (hourly, daily, monthly)
- [ ] 11.6 Implement response time analysis API
- [ ] 11.7 Implement satisfaction analysis API (trends, distribution)
- [ ] 11.8 Implement report export API (Excel and PDF)
- [ ] 11.9 Implement custom report generation API
- [ ] 11.10 Implement period comparison API

## 12. Notification System Module

- [ ] 12.1 Implement notification configuration management APIs
- [ ] 12.2 Implement WeChat template message integration
- [ ] 12.3 Implement in-app notification APIs (create, query, mark as read)
- [ ] 12.4 Implement notification sending service with channel routing
- [ ] 12.5 Implement notification templates for all event types
- [ ] 12.6 Implement batch notification support
- [ ] 12.7 Implement notification history query API
- [ ] 12.8 Implement user notification preference APIs
- [ ] 12.9 Implement quiet hours support
- [ ] 12.10 Add retry mechanism for failed notifications

## 13. System Security Module

- [ ] 13.1 Implement operation audit logging interceptor
- [ ] 13.2 Implement audit log query APIs
- [ ] 13.3 Implement manual database backup API
- [ ] 13.4 Implement automatic backup scheduled task
- [ ] 13.5 Implement backup file management (retention, cleanup)
- [ ] 13.6 Implement data restoration API
- [ ] 13.7 Implement password complexity validation
- [ ] 13.8 Implement password change API with session invalidation
- [ ] 13.9 Implement security monitoring for suspicious activities
- [ ] 13.10 Ensure all sensitive data is encrypted (passwords hashed, HTTPS enforced)

## 14. PC Admin Console - Project Setup

- [ ] 14.1 Initialize Vue 3 project with Vite
- [ ] 14.2 Install and configure UI library (Element Plus or Ant Design Vue)
- [ ] 14.3 Configure Vue Router for page navigation
- [ ] 14.4 Configure Vuex/Pinia for state management
- [ ] 14.5 Configure Axios for API requests with interceptors
- [ ] 14.6 Set up project structure (views, components, api, store, utils, router)
- [ ] 14.7 Create layout components (header, sidebar, main content area)
- [ ] 14.8 Implement login page with JWT token storage

## 15. PC Admin Console - Core Pages

- [ ] 15.1 Create dashboard page with statistics charts
- [ ] 15.2 Create work order list page with filtering and pagination
- [ ] 15.3 Create work order detail page with full history display
- [ ] 15.4 Create dispatch management page
- [ ] 15.5 Create organization management pages (department tree, user list, team management)
- [ ] 15.6 Create fault category management page (tree view with drag-drop sorting)
- [ ] 15.7 Create area management page (hierarchical tree view)
- [ ] 15.8 Create statistics and reports page with charts
- [ ] 15.9 Create notification configuration page
- [ ] 15.10 Create system settings page (roles, permissions, backup)
- [ ] 15.11 Create audit log viewer page

## 16. PC Admin Console - Advanced Features

- [ ] 16.1 Implement file upload component with preview
- [ ] 16.2 Implement rich text editor for work order descriptions
- [ ] 16.3 Implement chart components (line, bar, pie) for statistics
- [ ] 16.4 Implement export functionality (trigger backend export APIs)
- [ ] 16.5 Implement real-time notification badge updates
- [ ] 16.6 Implement responsive design for different screen sizes
- [ ] 16.7 Add loading states and error handling for all API calls
- [ ] 16.8 Implement form validation for all input forms
- [ ] 16.9 Add confirmation dialogs for destructive operations
- [ ] 16.10 Optimize performance (lazy loading, code splitting)

## 17. Reporter Mini Program - Project Setup

- [ ] 17.1 Initialize WeChat mini program project for reporter app
- [ ] 17.2 Configure app.json with pages and tabBar
- [ ] 17.3 Set up project structure (pages, components, utils, api)
- [ ] 17.4 Implement WeChat login and user binding
- [ ] 17.5 Create reusable components (image uploader, area selector, category selector)
- [ ] 17.6 Configure request interceptor for API calls with token
- [ ] 17.7 Design and implement UI theme (colors, fonts, spacing)

## 18. Reporter Mini Program - Core Pages

- [ ] 18.1 Create home page with quick report button and recent work orders
- [ ] 18.2 Create report submission page (area selection, category selection, description, photo/video upload)
- [ ] 18.3 Create my work orders list page with status filtering
- [ ] 18.4 Create work order detail page with progress timeline
- [ ] 18.5 Create acceptance page (accept/reject with reason)
- [ ] 18.6 Create evaluation page (star rating, multi-criteria, comments)
- [ ] 18.7 Create notification center page
- [ ] 18.8 Create user profile page with statistics
- [ ] 18.9 Create settings page (notification preferences, contact info)
## 19. Reporter Mini Program - Advanced Features

- [ ] 19.1 Implement image compression before upload
- [ ] 19.2 Implement video upload with progress indicator
- [ ] 19.3 Implement pull-to-refresh for work order list
- [ ] 19.4 Implement search functionality for work orders
- [ ] 19.5 Implement quick repeat report from history
- [ ] 19.6 Implement WeChat subscription message authorization
- [ ] 19.7 Add loading states and error handling
- [ ] 19.8 Implement empty states for lists
- [ ] 19.9 Add haptic feedback for button interactions
- [ ] 19.10 Optimize performance and reduce package size

## 20. Repairer Mini Program - Project Setup

- [ ] 20.1 Initialize WeChat mini program project for repairer app
- [ ] 20.2 Configure app.json with pages and tabBar
- [ ] 20.3 Set up project structure (pages, components, utils, api)
- [ ] 20.4 Implement WeChat login and user binding
- [ ] 20.5 Create reusable components (work order card, status badge, photo uploader)
- [ ] 20.6 Configure request interceptor with offline queue support
- [ ] 20.7 Design and implement UI theme optimized for field work

## 21. Repairer Mini Program - Core Pages

- [ ] 21.1 Create home page with assigned work order list and statistics
- [ ] 21.2 Create work order detail page with location info and contact
- [ ] 21.3 Create accept/reject page
- [ ] 21.4 Create repair execution page (start, add progress, upload photos, complete)
- [ ] 21.5 Create support request page
- [ ] 21.6 Create personal statistics page (completed count, avg time, rating)
- [ ] 21.7 Create work history page
- [ ] 21.8 Create notification center page
- [ ] 21.9 Create availability status toggle
- [ ] 21.10 Create settings page

## 22. Repairer Mini Program - Offline Support

- [ ] 22.1 Implement local storage for work order details caching
- [ ] 22.2 Implement offline queue for status updates
- [ ] 22.3 Implement offline queue for photo uploads
- [ ] 22.4 Implement network status detection
- [ ] 22.5 Implement auto-sync when network restored
- [ ] 22.6 Display offline indicator in UI
- [ ] 22.7 Handle sync conflicts (last-write-wins strategy)
- [ ] 22.8 Add sync status notifications

## 23. Testing - Backend

- [ ] 23.1 Test all authentication and authorization APIs
- [ ] 23.2 Test organization management APIs (CRUD operations, validation)
- [ ] 23.3 Test fault category management APIs
- [ ] 23.4 Test area management APIs
- [ ] 23.5 Test work order management APIs (creation, lifecycle, filtering, export)
- [ ] 23.6 Test dispatch management APIs (manual, intelligent, reassignment)
- [ ] 23.7 Test repair execution APIs
- [ ] 23.8 Test acceptance and evaluation APIs
- [ ] 23.9 Test statistics and reporting APIs
- [ ] 23.10 Test notification system APIs
- [ ] 23.11 Test security features (audit logging, backup/restore)
- [ ] 23.12 Test scheduled tasks (timeout alerts, auto-acceptance, backups)
- [ ] 23.13 Test file upload and storage
- [ ] 23.14 Test error handling and validation
- [ ] 23.15 Perform load testing for concurrent work order creation

## 24. Testing - PC Admin Console

- [ ] 24.1 Test login and authentication flow
- [ ] 24.2 Test dashboard statistics display
- [ ] 24.3 Test work order list filtering and pagination
- [ ] 24.4 Test work order detail view and history
- [ ] 24.5 Test dispatch operations (manual, intelligent, reassignment)
- [ ] 24.6 Test organization management (department, user, team, role)
- [ ] 24.7 Test fault category management (CRUD, sorting, templates)
- [ ] 24.8 Test area management (hierarchy, CRUD)
- [ ] 24.9 Test statistics and report generation
- [ ] 24.10 Test notification configuration
- [ ] 24.11 Test system settings and audit logs
- [ ] 24.12 Test file upload and preview
- [ ] 24.13 Test export functionality
- [ ] 24.14 Test responsive design on different screen sizes
- [ ] 24.15 Test error handling and validation messages

## 25. Testing - Reporter Mini Program

- [ ] 25.1 Test WeChat login and authorization
- [ ] 25.2 Test report submission with all field types
- [ ] 25.3 Test photo and video upload
- [ ] 25.4 Test work order list display and filtering
- [ ] 25.5 Test work order detail view with progress updates
- [ ] 25.6 Test acceptance flow (accept/reject)
- [ ] 25.7 Test evaluation submission
- [ ] 25.8 Test notification display and interaction
- [ ] 25.9 Test search functionality
- [ ] 25.10 Test quick repeat report
- [ ] 25.11 Test profile and settings
- [ ] 25.12 Test on different WeChat versions and devices
- [ ] 25.13 Test network error handling
- [ ] 25.14 Test UI on different screen sizes

## 26. Testing - Repairer Mini Program

- [ ] 26.1 Test WeChat login and authorization
- [ ] 26.2 Test work order list display and filtering
- [ ] 26.3 Test work order detail view with location info
- [ ] 26.4 Test accept/reject flow
- [ ] 26.5 Test repair execution (start, progress updates, completion)
- [ ] 26.6 Test photo upload during repair
- [ ] 26.7 Test support request
- [ ] 26.8 Test personal statistics display
- [ ] 26.9 Test work history
- [ ] 26.10 Test availability status toggle
- [ ] 26.11 Test offline operation (status updates, photo caching)
- [ ] 26.12 Test auto-sync when network restored
- [ ] 26.13 Test notification display
- [ ] 26.14 Test on different WeChat versions and devices
- [ ] 26.15 Test in weak network conditions

## 27. Bug Fixes and Optimization

- [ ] 27.1 Fix all bugs discovered during testing
- [ ] 27.2 Optimize database queries with slow performance
- [ ] 27.3 Optimize API response times
- [ ] 27.4 Optimize frontend bundle size
- [ ] 27.5 Optimize mini program package size (use subpackages if needed)
- [ ] 27.6 Optimize image loading and caching
- [ ] 27.7 Add error tracking and logging
- [ ] 27.8 Improve error messages for better user experience
- [ ] 27.9 Add input validation and sanitization
- [ ] 27.10 Review and fix security vulnerabilities

## 28. Documentation and Deployment

- [ ] 28.1 Write API documentation (Swagger/OpenAPI)
- [ ] 28.2 Write database schema documentation
- [ ] 28.3 Write deployment guide (environment setup, configuration, database initialization)
- [ ] 28.4 Write admin user manual (all features with screenshots)
- [ ] 28.5 Write reporter user manual (mini program usage)
- [ ] 28.6 Write repairer user manual (mini program usage)
- [ ] 28.7 Write customization guide (categories, areas, workflows)
- [ ] 28.8 Write troubleshooting guide
- [ ] 28.9 Prepare demo data and initialization scripts
- [ ] 28.10 Create deployment package with all deliverables
- [ ] 28.11 Test deployment on clean environment
- [ ] 28.12 Prepare WeChat mini program for submission and review
