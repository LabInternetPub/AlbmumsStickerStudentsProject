# Sticker Collection App - Backend

## Project Overview

The Sticker Collection App is a backend application that allows users to create, manage, and trade digital sticker albums. It supports various user roles (Free, Premium, Admin), each with distinct permissions and capabilities. The project was designed to provide robust API endpoints for sticker collection management and trading.

While the backend is complete and well-tested, we started developing a frontend for this application but couldn't finish it by the project’s due date. However, we plan to complete the frontend development during the upcoming winter.

---

## Features

- **Admin Role**:
  - Manage users, albums, stickers, and trades.
  - Monitor platform activity with advanced endpoints.
  
- **Premium Role**:
  - Send messages, create trades, and manage stickers.
  - Access exclusive functionalities such as gifting stickers.
  
- **Free Role**:
  - Basic functionalities such as browsing albums and collecting stickers.

---

## API Endpoints

### **Authentication**
1. `POST /api/auth/login`  
   - Login a user with basic authentication (email and password).
2. `POST /api/auth/register`  
   - Register a new user with a name, email, and password.

---

### **Admin Endpoints**
1. `GET /api/admin/users`  
   - Retrieve a list of all users.  
2. `GET /api/admin/users/registered`  
   - Retrieve users registered within a specific time period.  
3. `DELETE /api/admin/users/{email}`  
   - Delete a specific user by email.  
4. `POST /api/admin/albums`  
   - Create a new album.  
5. `POST /api/admin/albums/{albumId}/sections`  
   - Add a section to an existing album.  
6. `POST /api/admin/albums/{albumId}/sections/{sectionId}/stickers`  
   - Add a sticker to a specific section of an album.  
7. `PUT /api/admin/albums/{albumId}/toggle`  
   - Toggle the visibility of an album.  
8. `GET /api/admin/stickers`  
   - Retrieve a list of all stickers.  
9. `GET /api/admin/albums/{albumId}/followers`  
   - Retrieve a list of users following a specific album.  
10. `GET /api/admin/trades`  
    - Retrieve a list of all trades.

---

### **Premium Endpoints**
1. `POST /api/premium/messages`  
   - Send a message to another user.  
2. `GET /api/premium/stickers/spare`  
   - Find users with spare copies of a specific sticker.  
3. `POST /api/premium/stickers/gift`  
   - Gift a sticker to another user.  
4. `POST /api/premium/trade`  
   - Create a trade request.  
5. `PUT /api/premium/trade/{tradeId}/request`  
   - Request a sticker in a trade.  
6. `DELETE /api/premium/trade/{tradeId}/request`  
   - Remove a requested sticker from a trade.  
7. `PUT /api/premium/trade/{tradeId}/offer`  
   - Offer a sticker in a trade.  
8. `DELETE /api/premium/trade/{tradeId}/offer`  
   - Remove an offered sticker from a trade.  
9. `PUT /api/premium/trade/{tradeId}/accept`  
   - Accept a trade.  
10. `PUT /api/premium/trades/{tradeId}/decline`  
    - Decline a trade.  
11. `POST /api/premium/transaction`  
    - Post a sticker for sale.  
12. `PUT /api/premium/transactions/{transactionId}`  
    - Buy a sticker from the marketplace.  
13. `DELETE /api/premium/transaction/{transactionId}`  
    - Remove a sticker from sale.

---

### **Free Endpoints**
1. `GET /api/users/recommendations`  
   - Get sticker or album recommendations for the user.  
2. `GET /api/users/leaderboard`  
   - Retrieve the leaderboard of top collectors.  
3. `POST /api/users/balance`  
   - Add balance to the user's account.  
4. `PUT /api/users/update`  
   - Update user details (e.g., name).  
5. `GET /api/users/albums/{albumId}/details`  
   - Retrieve details of a specific album.  
6. `POST /api/users/albums/{albumId}`  
   - Start collecting an album.  
7. `GET /api/users/stickers`  
   - Retrieve the user's collected stickers.  
8. `POST /api/users/stickers`  
   - Add a sticker to the user's collection.  
9. `GET /api/users/forums`  
   - Retrieve all forums.  

---

## Postman Collection

To make testing easier, we’ve included a **Postman Collection** file named `Stickers.postman_collection.json`. This file contains all the API endpoints and can be imported into Postman to test the backend.

### Importing the Postman Collection:
1. Open Postman.
2. Click on **File > Import**.
3. Select the `Stickers.postman_collection.json` file.
4. Once imported, you can explore and test all available endpoints with sample requests.

---

## Future Plans

We started working on the frontend for this application but couldn’t complete it by the project’s due date. The frontend is planned to be developed over the winter, and we aim to deliver a seamless user interface to complement the backend functionalities.

---



# Frontend Overview

The frontend for the Sticker Collection App is currently under development. At this stage, the following features have been implemented:

### **Implemented Features**

1. **Login Page**:
   - Fully functional user login page.
   - Allows users to authenticate using their email and password.
   - Successfully retrieves and stores tokens for API requests.

2. **Forums**:
   - Displays a list of available forums.
   - Users can view individual forums and participate in forum chats.
   - Forum leaderboard is accessible to show active participants.

3. **User Chats**:
   - Allows users to initiate and participate in one-on-one conversations.
   - Chat interface supports sending and receiving messages in real-time.

---

### **Planned Development**

While these features are functional, the rest of the frontend remains incomplete. Features such as album management, sticker trading, and user dashboards are planned for implementation during the upcoming winter.

### **Technology Stack**
The frontend is being built using:
- **Vite** for the UI.
- **Axios** for API communication.

---

### **How to Use the Current Frontend**

1. **Clone the Repository**:
   ```bash
   git clone <frontend-repository-url>
   ```
2. **Navigate to the Frontend Directory**:
   ```bash
   cd sticker-collection-frontend
   ```
3. **Install Dependencies**:
   ```bash
   npm install
   ```
4. **Run the Development Server**:
   ```bash
   npm run dev
   ```
5. **Access the Frontend**:
   Open your browser and navigate to the URL provided by Vite (e.g., [http://localhost:5173](http://localhost:5173)).

---

### **Additional Notes**
- Ensure your backend is running and accessible to allow API calls to work correctly.
- Vite provides hot module replacement (HMR), so changes made in the codebase will reflect instantly in the browser during development.

We appreciate your patience as we continue developing the frontend to complement the powerful backend functionalities. Stay tuned for updates!


