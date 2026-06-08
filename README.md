# 💸 Flash Cash — API Spring Boot

Application de virement d'argent entre utilisateurs.

---

## 🚀 Lancer le projet

```bash
mvn spring-boot:run
```

L'application démarre sur **http://localhost:8080**

### Comptes de démo (créés automatiquement)
| Email | Mot de passe | Solde initial |
|---|---|---|
| alice@example.com | password123 | 500€ |
| bob@example.com | password123 | 200€ |
| charlie@example.com | password123 | 150€ |

> Alice et Bob sont déjà connectés entre eux.

---

## 🗄️ Console H2 (base de données)
URL : http://localhost:8080/h2-console
- JDBC URL : `jdbc:h2:mem:flashcashdb`
- Username : `sa`
- Password : *(vide)*

---

## 🔐 Authentification

### S'inscrire
```http
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "Alice",
  "lastName": "Martin",
  "email": "alice@example.com",
  "password": "password123"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "alice@example.com",
  "fullName": "Alice Martin"
}
```

---

### Se connecter
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "alice@example.com",
  "password": "password123"
}
```

---

## 👤 Utilisateur

> ⚠️ Tous les endpoints ci-dessous nécessitent le header :
> `Authorization: Bearer <token>`

### Mon profil
```http
GET /api/users/me
```

**Réponse :**
```json
{
  "id": 1,
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Martin",
  "fullName": "Alice Martin",
  "balance": 500.00,
  "createdAt": "2024-01-15T10:30:00"
}
```

---

### Ajouter une connexion (ami)
```http
POST /api/users/connections
Content-Type: application/json

{
  "email": "charlie@example.com"
}
```

---

### Lister mes connexions
```http
GET /api/users/connections
```

---

## 💳 Transactions

### Déposer de l'argent
```http
POST /api/transactions/deposit
Content-Type: application/json

{
  "amount": 100.00,
  "description": "Dépôt initial"
}
```

**Réponse :**
```json
{
  "id": 1,
  "amount": 100.00,
  "fee": 0.00,
  "netAmount": 100.00,
  "type": "DEPOSIT",
  "description": "Dépôt initial",
  "createdAt": "2024-01-15T10:35:00"
}
```

---

### Virer de l'argent à un ami
```http
POST /api/transactions/transfer
Content-Type: application/json

{
  "receiverEmail": "bob@example.com",
  "amount": 50.00,
  "description": "Remboursement resto"
}
```

> 📌 **Règle des frais** : 0.5% prélevés sur le montant.
> - Alice envoie 50€ → débité = 50 + 0.25 = **50.25€**
> - Bob reçoit 50 - 0.25 = **49.75€**

---

### Retirer vers son compte bancaire
```http
POST /api/transactions/withdraw
Content-Type: application/json

{
  "amount": 75.00,
  "description": "Retrait mensuel"
}
```

---

### Historique des transactions
```http
GET /api/transactions/history
```

---

## 🏗️ Structure du projet

```
src/main/java/com/flashcash/
├── config/
│   ├── DataInitializer.java    ← Données de démo
│   ├── JwtAuthFilter.java      ← Filtre JWT
│   ├── JwtUtils.java           ← Génération/validation token
│   └── SecurityConfig.java     ← Configuration Spring Security
├── controller/
│   ├── AuthController.java     ← /api/auth/**
│   ├── UserController.java     ← /api/users/**
│   └── TransactionController.java ← /api/transactions/**
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── AuthResponse.java
│   ├── UserResponse.java
│   ├── AddFriendRequest.java
│   ├── TransactionRequest.java
│   └── TransactionResponse.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── BadRequestException.java
│   ├── InsufficientFundsException.java
│   └── ResourceNotFoundException.java
├── model/
│   ├── User.java               ← Entité utilisateur
│   └── Transaction.java        ← Entité transaction
├── repository/
│   ├── UserRepository.java
│   └── TransactionRepository.java
├── service/
│   ├── AuthService.java        ← Inscription / Connexion
│   ├── UserService.java        ← Profil / Amis
│   └── TransactionService.java ← Dépôt / Virement / Retrait
└── FlashCashApplication.java
```

---

## 🧪 Tests

```bash
mvn test
```

Tests couverts :
- ✅ Inscription et connexion
- ✅ Doublon d'email
- ✅ Dépôt
- ✅ Virement avec calcul des frais
- ✅ Virement — solde insuffisant
- ✅ Virement vers soi-même (interdit)
- ✅ Ajout d'ami en doublon
- ✅ Retrait avec frais
- ✅ Historique des transactions
