<script>
import api from '../api/api';

export default {
  name: 'Home',
  data() {
    return {
      albums: [],
    };
  },
  async mounted() {
    try {
      const response = await api.get('/albums');
      this.albums = response.data;
    } catch (error) {
      console.error('Error fetching albums:', error);
    }
  },
};
</script>

<template>
  <div>
    <h2>Albums</h2>
    <ul>
      <li v-for="album in albums" :key="album.id">{{ album.name }}</li>
    </ul>
  </div>
</template>
