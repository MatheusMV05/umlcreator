export interface UMLDiagram {
  id: string
  name: string
  content: string
  createdAt: Date
  updatedAt: Date
}

export interface EditorSettings {
  theme: 'vs-dark' | 'light'
  fontSize: number
  minimap: boolean
  wordWrap: 'on' | 'off'
}

export type DiagramType = 'class' | 'sequence' | 'usecase' | 'activity' | 'component' | 'state'

export const DIAGRAM_TEMPLATES: Record<DiagramType, string> = {
  class: `@startuml
class User {
  +id: string
  +name: string
  +email: string
  +login()
  +logout()
}

class Order {
  +id: string
  +date: Date
  +total: number
  +addItem()
  +removeItem()
}

User "1" -- "*" Order : places
@enduml`,
  sequence: `@startuml
actor User
participant "Web App" as App
participant "API Server" as API
database "Database" as DB

User -> App: Login Request
App -> API: Authenticate
API -> DB: Query User
DB --> API: User Data
API --> App: Auth Token
App --> User: Login Success
@enduml`,
  usecase: `@startuml
left to right direction
actor Customer
actor Admin

rectangle "E-Commerce System" {
  Customer -- (Browse Products)
  Customer -- (Add to Cart)
  Customer -- (Checkout)
  Admin -- (Manage Products)
  Admin -- (View Orders)
  (Checkout) .> (Process Payment) : include
}
@enduml`,
  activity: `@startuml
start
:User opens application;
if (User logged in?) then (yes)
  :Show dashboard;
else (no)
  :Show login form;
  :User enters credentials;
  if (Valid credentials?) then (yes)
    :Authenticate user;
    :Show dashboard;
  else (no)
    :Show error message;
    stop
  endif
endif
:User performs actions;
stop
@enduml`,
  component: `@startuml
package "Frontend" {
  [Web Application]
  [Mobile App]
}

package "Backend" {
  [API Gateway]
  [Auth Service]
  [User Service]
  [Order Service]
}

database "Database" {
  [PostgreSQL]
  [Redis Cache]
}

[Web Application] --> [API Gateway]
[Mobile App] --> [API Gateway]
[API Gateway] --> [Auth Service]
[API Gateway] --> [User Service]
[API Gateway] --> [Order Service]
[User Service] --> [PostgreSQL]
[Order Service] --> [PostgreSQL]
[Auth Service] --> [Redis Cache]
@enduml`,
  state: `@startuml
[*] --> Idle

Idle --> Processing : submit
Processing --> Success : complete
Processing --> Error : fail
Success --> Idle : reset
Error --> Idle : retry
Error --> [*] : cancel
Success --> [*] : close
@enduml`
}
