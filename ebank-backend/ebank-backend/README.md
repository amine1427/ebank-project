# eBank Backend (Spring Boot 3)

Ce projet respecte le cahier de charges du PDF:
- Spring Boot 3, Spring Security + JWT (JJWT)
- DTO, IOC, AOP (AOP via @RestControllerAdvice + @Transactional)
- UC: Auth, Ajouter client, Nouveau compte, Dashboard, Virement
- RG_1: mot de passe crypté (BCrypt)
- RG_2: "Login ou mot de passe erronés"
- RG_3: Token 1h + message "Session invalide, veuillez s'authentifier"
- Message 403: "Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur"

## Pré-requis
- JDK 17
- Maven (ou Maven intégré IntelliJ)

## Lancer ce soir sans MySQL (DEV)
Par défaut le profil `dev` utilise **H2 en mémoire**, donc **pas besoin d'installer MySQL**.

### Dans IntelliJ
1. `Open` le dossier `ebank-backend`
2. Attendre l'indexation
3. Lancer `EbankBackendApplication`

H2 console: http://localhost:8080/h2-console
JDBC URL: `jdbc:h2:mem:ebank` / user `sa` / password vide

## Comptes seedés
- AGENT_GUICHET: `agent` / `agent123`
- CLIENT: `client` / `client123`

## API rapide (Postman)
### 1) Login
POST `http://localhost:8080/api/auth/login`
Body JSON:
```json
{ "login": "agent", "password": "agent123" }
```

Récupérer `token`.

### 2) Ajouter client (AGENT_GUICHET)
POST `/api/admin/clients`
Header: `Authorization: Bearer <token>`
```json
{
  "firstName":"Sara",
  "lastName":"Amine",
  "identityNumber":"CIN999999",
  "birthDate":"2001-05-10",
  "email":"sara.amine@mail.com",
  "postalAddress":"Tunis"
}
```
Réponse contient `login` + `temporaryPassword` (et en profil dev c'est aussi loggé en console).

### 3) Nouveau compte bancaire (AGENT_GUICHET)
POST `/api/admin/accounts`
```json
{ "rib":"FR7630006000011234567890189", "clientIdentityNumber":"CIN999999" }
```

### 4) Dashboard (CLIENT)
POST `/api/auth/login` avec login/password du client, puis:
GET `/api/client/dashboard`
ou: `/api/client/dashboard?rib=<RIB>`

### 5) Pagination opérations
GET `/api/client/accounts/{rib}/operations?page=0&size=10`

### 6) Nouveau virement (CLIENT)
POST `/api/client/transfer`
```json
{
  "fromRib":"FR7630006000011234567890189",
  "amount": 10.50,
  "toRib":"FR7630006000011234567890189",
  "motif":"Test"
}
```

## Mode MySQL (quand vous l'aurez)
- Installer MySQL 8
- Créer base `ebank` (optionnel)
- Lancer avec profile mysql:
  - VM options: `-Dspring.profiles.active=mysql`
  - Modifier `application-mysql.yml` user/password
