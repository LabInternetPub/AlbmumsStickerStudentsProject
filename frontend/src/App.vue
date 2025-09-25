
<template>
  <div id="app">
    <Navbar :isAuthenticated="isAuthenticated" @logout="logout" />
    <router-view />
  </div>
</template>

<script>
import Navbar from './components/Navbar.vue';

export default {
  components: {
    Navbar, // Register the Navbar component
  },
  data() {
    return {
      isAuthenticated: !!localStorage.getItem('token'),
    };
  },
  methods: {
    logout() {
      // Clear token and update auth state
      localStorage.removeItem('token');
      this.isAuthenticated = false;

      // Redirect to login
      this.$router.push('/login');
    },
  },
  watch: {
    // Update authentication status dynamically on route change
    $route() {
      this.isAuthenticated = !!localStorage.getItem('token');
    },
  },
};
</script>

<style>
/* Reset all default margins and paddings */
html, body {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  width: 100vw; /* Viewport width */
  height: 100vh; /* Viewport height */
  overflow: hidden; /* Prevent scrolling */
}

/* Make the app container take the full screen */
#app {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  overflow: hidden; /* Prevent scrolling within the app */
}

footer {
  height: 20px; /* Fixed height for footer */
  background-color: #222;
  color: #fff;
  text-align: center;
  line-height: 60px; /* Center content vertically */
  flex-shrink: 0; /* Prevent footer from shrinking */
  width: 100%; /* Full width */
}


</style>



