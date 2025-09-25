<template>
  <nav :class="{ hidden: !$route.name || $route.name === 'Login' }">
    <div class="nav-container">
      <div class="brand">Stickify</div>
      <ul>
        <li>
          <router-link to="/feed">Feed</router-link>
        </li>
        <li>
          <router-link to="/albums">Albums</router-link>
        </li>
        <li>
          <router-link to="/collections">Your Collections</router-link>
        </li>
        <li>
          <router-link to="/social">Social</router-link>
        </li>
        <li>
          <router-link to="/profile">Profile</router-link>
        </li>
        <li>
          <router-link to="/premium">Premium</router-link>
        </li>
        <li>
          <button @click="$emit('logout')">Logout</button>
        </li>

      </ul>
    </div>
  </nav>
</template>

<script>
export default {

};
</script>

<style scoped src="../assets/navbar.css"></style>
