<template>
  <body>
  <header>Welcome to Your Feed</header>
  <main>
    <div class="sidebar">
    </div>
    <div class="feed">
      <h2>Latest Updates</h2>
      <p>Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus lacinia odio vitae vestibulum.</p>
      <p>Curabitur venenatis, nisl in bibendum commodo, sapien justo cursus urna.</p>
      <button>Load More</button>
    </div>
  </main>

  </body>

</template>

<script>
import api from '../api/api';

export default {
  name: 'Feed',
  data() {
    return {
    };
  },
  async mounted() {

  },
};
</script>

<style scoped src="../assets/styles.css"></style>


