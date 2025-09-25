<template>
  <body>
  <header>Follow Forums to discuss and share your collections!</header>
  <main>
    <!-- Sidebar for Chats -->
    <div class="sidebar">
      <template v-if="!selectedChat">
        <h2>Active Users</h2>
        <div class="chat-list">
          <h3
              v-for="user in users"
              :key="user.email"
              @click="selectChat(user.email)"
          >
            {{ user.email }}
          </h3>
        </div>
      </template>

      <!-- Chat Messages Section -->
      <div class="chat-messages" v-if="selectedChat">
        <button @click="backToChats">← Back to Chats</button>
        <h2>Chat with {{ selectedChat }}</h2>
        <div class="messages">
          <div
              class="message"
              v-for="(message, index) in chats[selectedChat]?.messages || []"
              :key="index"
          >
            <p>
              <strong>{{ message.user }}:</strong> {{ message.text }}
            </p>
            <p class="message-date">{{ message.date }}</p>
          </div>
        </div>
        <div class="message-input">
          <input
              v-model="newChatMessage"
              placeholder="Type a message..."
              @keyup.enter="sendDirectMessage"
          />
          <div class="one-time-option">
            <label>
              <input
                  type="checkbox"
                  v-model="isOneTime"
              />
            </label>
          </div>
          <button @click="sendDirectMessage">Send</button>
        </div>
      </div>

    </div>


    <!-- Forums Section -->
    <div class="forum" :class="{ hidden: selectedForum }" v-if="!selectedForum">
      <div class="forum-list">
        <h2>Forum Leaderboard</h2>
        <div
            class="forum-card"
            v-for="forum in forums"
            :key="forum.id"
            @click="selectForum(forum.id)"
        >
          <h3>{{ forum.forumAlbum }}</h3>
          <p>Messages Sent: {{ forum.messagesSent }}</p>
        </div>
      </div>
    </div>

    <!-- Forum Messages -->
    <div class="forum-messages" v-if="selectedForum">
      <button @click="backToForums">← Back to Forums</button>
      <h2>{{ currentForum.title }}</h2>
      <div class="messages">
        <div
            class="message"
            v-for="(message, index) in currentForum.messages"
            :key="index"
        >
          <p><strong>{{ message.user }}:</strong> {{ message.text }}</p>
        </div>
      </div>
      <div class="message-input">
        <input
            v-model="newMessage"
            placeholder="Type a message..."
            @keyup.enter="sendMessage"
        />
        <button @click="sendMessage">Send</button>
      </div>
    </div>
  </main>
  </body>
</template>

<script>
import api from "../api/api"; // Adjust the path if necessary

export default {
  data() {
    return {
      users: [], // For storing active users fetched from the leaderboard
      selectedChat: null, // ID or email of the selected chat user
      chats: [], // Can be populated with user messages later
      newChatMessage: "", // Text for a new chat message
      forums: [],
      selectedForum: null, // ID of the selected forum
      newMessage: "", // Text for a new forum message
      messages: [], // Messages for the selected forum
      isOneTime: false, // Track the one-time message status
    };
  },

  computed: {
    currentForum() {
      return this.forums.find((forum) => forum.id === this.selectedForum);
    },
    currentChat() {
      return this.chats.find((chat) => chat.id === this.selectedChat);
    },
  },
  methods: {

    async selectForum(forumId) {
      this.selectedForum = forumId; // Set the selected forum ID
      try {
        const token = localStorage.getItem("token");
        const response = await api.get(`/users/forums/${forumId}/messages`, {
          headers: {
            Authorization: `Bearer ${token.trim()}`, // Add the token in the Authorization header
          },
        });

        // Map the API response to the current forum's messages
        const forum = this.forums.find((forum) => forum.id === forumId);
        if (forum) {
          forum.messages = response.data.map((message) => ({
            user: message.sender_email === localStorage.getItem("email") ? "You" : message.sender_email,
            text: message.content, // Message content
            date: new Date(message.dateSent).toLocaleString(), // Format the date
          }));
        }

        console.log(`Messages for forum ${forumId} fetched successfully:`, forum.messages);
      } catch (error) {
        console.error(`Error fetching messages for forum ${forumId}:`, error.response?.data || error.message);
      }
    },

    async fetchForums() {
      try {
        const response = await api.get("/users/forums/leaderboard");
        this.forums = response.data; // Update forums with API response data
      } catch (error) {
        console.error("Error fetching forums:", error);
      }
    },
    async fetchUsers() {
      try {
        const token = localStorage.getItem("token");
        const loggedInUser = localStorage.getItem("email"); // Store email during login
        const response = await api.get("/users/leaderboard", {
          headers: {
            Authorization: `Bearer ${token.trim()}`,
          },
        });

        // Exclude the logged-in user from the list
        this.users = response.data
            .filter((user) => user.email !== loggedInUser)
            .map((user) => ({
              email: user.email,
              messagesSent: user.messagesSent,
            }));

        console.log("Filtered active users:", this.users);
      } catch (error) {
        console.error("Error fetching active users:", error.response?.data || error.message);
      }
    },

    async selectChat(email) {
      this.selectedChat = email;

      // Fetch the conversation for the selected user
      try {
        const token = localStorage.getItem("token");
        const response = await api.get(`/users/messages/${email}`, {
          headers: {
            Authorization: `Bearer ${token.trim()}`,
          },
        });

        // Map the API response to the chat format
        this.chats[email] = {
          messages: response.data.map((message) => ({
            user: message.sender_email === localStorage.getItem("email") ? "You" : message.sender_email, // Sender's name
            text: message.content, // Message content
            date: new Date(message.dateSent).toLocaleString(), // Format the date
          })),
        };

        console.log(`Conversation with ${email} fetched successfully:`, this.chats[email].messages);
      } catch (error) {
        console.error(`Error fetching conversation with ${email}:`, error.response?.data || error.message);
      }
    },

    backToChats() {
      this.selectedChat = null; // Clear the selected chat
    },
    backToForums() {
      this.selectedForum = null;
    },

    async sendMessage() {
      if (this.newMessage.trim() === "") return;

      try {
        const token = localStorage.getItem("token");
        const forumId = this.selectedForum;

        // Prepare the message payload
        const requestBody = {
          content: this.newMessage.trim(),
        };

        // Send the message to the backend
        const response = await api.post(`/users/forums/${forumId}/messages`, requestBody, {
          headers: {
            Authorization: `Bearer ${token.trim()}`,
          },
        });

        // Update the local messages list with the new message
        const forum = this.forums.find((forum) => forum.id === forumId);
        if (forum) {
          forum.messages.push({
            user: "You", // Assuming the current user is the sender
            text: response.data.content, // Message content from the backend response
            date: new Date(response.data.dateSent).toLocaleString(), // Format the date
          });
        }

        // Clear the input field
        this.newMessage = "";

        console.log("Message sent successfully:", response.data);
      } catch (error) {
        console.error("Error sending message:", error.response?.data || error.message);
      }
    },
    async sendDirectMessage() {
      if (this.newChatMessage.trim() === "") return;

      try {
        const token = localStorage.getItem("token");
        const requestBody = {
          content: this.newChatMessage.trim(),
          receiver_email: this.selectedChat, // The email of the recipient
          oneTime: this.isOneTime, // Whether the message is one-time
        };

        const response = await api.post("/premium/messages", requestBody, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        console.log("Message sent successfully:", response.data);

        // Add the new message locally to the chat
        if (this.chats[this.selectedChat]) {
          this.chats[this.selectedChat].messages.push({
            user: "You",
            text: requestBody.content,
            date: new Date().toLocaleString(),
            oneTime: requestBody.oneTime, // Track whether this was a one-time message
          });
        }

        // Clear the input field and reset the one-time toggle
        this.newChatMessage = "";
        this.isOneTime = false;
      } catch (error) {
        console.error("Error sending direct message:", error.response?.data || error.message);
      }
    },

  },
  created() {
    this.fetchForums(); // Fetch forums when the component is created
    this.fetchUsers();
  },
};
</script>

<style scoped src="../assets/forums.css"></style>
