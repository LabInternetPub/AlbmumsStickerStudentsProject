<template>

      <body>
      <div class="container" :class="{ 'right-panel-active': isRightPanelActive }" id="container">
        <!-- Sign-Up Form -->
        <div class="form-container sign-up-container">
          <form @submit.prevent="handleSignUp">
            <h1>Create Account</h1>

            <input v-model="name" type="text" placeholder="Name" required />
            <input v-model="secondName" type="text" placeholder="LastName" required />
            <input v-model="email" type="email" placeholder="Email" required />
            <input v-model="password" type="password" placeholder="Password" required />
            <input v-model="birthdate" type="date" required />
            <button type="submit">Sign Up</button>
          </form>
        </div>

        <!-- Sign-In Form -->
        <div class="form-container sign-in-container">
          <form @submit.prevent="handleLogin">
            <h1>Sign in</h1>
            <input v-model="email" type="email" placeholder="Email" required />
            <input v-model="password" type="password" placeholder="Password" required />

            <button type="submit">Sign In</button>
          </form>
        </div>

        <!-- Overlay -->
        <div class="overlay-container">
          <div class="overlay">
            <div class="overlay-panel overlay-left">
              <h1>Welcome Back!</h1>
              <p>Login with your personal info to access your collections!</p>
              <button class="ghost" @click="toggleRightPanel(false)">Sign In</button>
            </div>
            <div class="overlay-panel overlay-right">
              <h1>New Here?</h1>
              <p>Enter your personal details and start collecting stickers</p>
              <button class="ghost" @click="toggleRightPanel(true)">Sign Up</button>
            </div>
          </div>
        </div>
      </div></body>

</template>


<script>
import api from '../api/api';

export default {
  name: 'Login',
  data() {
    return {
      email: '',
      password: '',
      name: '',
      secondName: '',
      birthdate: '',
      isRightPanelActive: false,
      error: null,
    };
  },
  methods: {
    toggleRightPanel(status) {
      this.isRightPanelActive = status;
    },
    async handleLogin() {
      try {
        const credentials = btoa(`${this.email}:${this.password}`);
        const response = await api.post(
            '/auth/login',
            {},
            {
              headers: {
                Authorization: `Basic ${credentials}`,
              },
            }
        );

        console.log('Login successful:', response.data);

        localStorage.setItem('token', response.data);
        localStorage.setItem('email', this.email);
        this.$router.push('/feed');
      } catch (error) {
        console.error('Login failed:', error);
        this.error = 'Invalid email or password.';
      }
    },
    async handleSignUp() {
      try {
        const requestBody = {
          name: this.name,
          secondName: this.secondName,
          email: this.email,
          password: this.password,
          dateOfBirth: this.birthdate, // Use "dateOfBirth" instead of "birthdate"
        };

        console.log('Sign-up request body:', requestBody); // Debugging log

        // Replace the API URL with the actual endpoint
        const response = await api.post('/auth/register', requestBody);

        console.log('Sign-up successful:', response.data);

        localStorage.setItem('token', response.data);

        // Handle successful signup (e.g., redirect, show success message, etc.)
        this.$router.push('/feed'); // Example redirect after sign-up
      } catch (error) {
        console.error('Sign-up failed:', error.response?.data || error.message);
        this.error = error.response?.data?.message || 'An error occurred during sign-up.';
      }
    },

  },
};
</script>


<style scoped src="../assets/login.css"></style>