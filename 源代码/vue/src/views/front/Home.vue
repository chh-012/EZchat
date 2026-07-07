<template>
  <div>
    <!--轮播图部分-->
    <div class="carousel-wrapper">
      <el-carousel
        :interval="4000"
        type=""
        height="380px"
        class="home-carousel"
        indicator-position="outside"
      >
        <el-carousel-item v-for='(carousel, index) in carouselData' :key='index'>
          <div class="carousel-item-wrapper">
            <a :href="carousel.link || '#'" class="carousel-link">
              <el-image
                class="carousel-image"
                :src="carousel.url"
                fit="cover"
                :preview-src-list="[]"
              >
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture"></i>
                </div>
              </el-image>
              <!-- 渐变遮罩层 -->
              <div class="carousel-overlay"></div>
              <!-- 文字内容层 -->
              <div class="carousel-content">
                <div class="carousel-icon-wrapper">
                  <i class="el-icon-star-on carousel-icon"></i>
                </div>
                <h2 class="carousel-title">MyProject</h2>
                <p class="carousel-subtitle">我的项目</p>
                <div class="carousel-features">
                  <span class="feature-item">
                    <i class="el-icon-search feature-icon"></i>
                    <span>快速检索</span>
                  </span>
                  <span class="feature-item">
                    <i class="el-icon-lock feature-icon"></i>
                    <span>安全可靠</span>
                  </span>
                  <span class="feature-item">
                    <i class="el-icon-chat-line-round feature-icon"></i>
                    <span>信息可视化</span>
                  </span>
                </div>
              </div>
            </a>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>
    <!--内容部分-->

  </div>

</template>

<script>

export default {
  name: "FrontHome",
  data() {
    return {
      carouselData: [],
    }
  },

  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get("/carousel").then(res => {
        this.carouselData = res.data
      })
    },
  }
}
</script>

<style scoped>
/* 轮播图样式 */
.carousel-wrapper {
  position: relative;
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.carousel-wrapper:hover {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.home-carousel {
  border-radius: 12px;
  overflow: hidden;
}

.carousel-item-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.carousel-link {
  display: block;
  width: 100%;
  height: 100%;
  position: relative;
  text-decoration: none;
  cursor: pointer;
}

.carousel-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 48px;
}

.carousel-link:hover .carousel-image {
  transform: scale(1.05);
}

/* 渐变遮罩层 */
.carousel-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    135deg,
    rgba(64, 158, 255, 0.7) 0%,
    rgba(103, 194, 58, 0.6) 50%,
    rgba(245, 108, 108, 0.5) 100%
  );
  z-index: 1;
}

/* 文字内容层 */
.carousel-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 2;
  color: #fff;
  width: 90%;
  max-width: 800px;
  animation: fadeInUp 0.8s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translate(-50%, -40%);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%);
  }
}

.carousel-icon-wrapper {
  margin-bottom: 20px;
  animation: bounceIn 1s ease;
}

@keyframes bounceIn {
  0% {
    opacity: 0;
    transform: scale(0.3);
  }
  50% {
    opacity: 1;
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

.carousel-icon {
  font-size: 64px;
  color: #fff;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.carousel-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 15px 0;
  text-shadow: 0 2px 15px rgba(0, 0, 0, 0.3);
  letter-spacing: 2px;
  animation: slideInLeft 0.8s ease 0.2s both;
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.carousel-subtitle {
  font-size: 20px;
  margin: 0 0 30px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  letter-spacing: 1px;
  animation: slideInRight 0.8s ease 0.4s both;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.carousel-features {
  display: flex;
  justify-content: center;
  gap: 40px;
  flex-wrap: wrap;
  animation: fadeIn 1s ease 0.6s both;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  background: rgba(255, 255, 255, 0.2);
  padding: 10px 20px;
  border-radius: 25px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-3px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.feature-icon {
  font-size: 20px;
  color: #fff;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .carousel-content {
    width: 95%;
  }

  .carousel-icon {
    font-size: 48px;
  }

  .carousel-title {
    font-size: 28px;
  }

  .carousel-subtitle {
    font-size: 16px;
  }

  .carousel-features {
    gap: 15px;
  }

  .feature-item {
    font-size: 14px;
    padding: 8px 15px;
  }
}

@media screen and (max-width: 480px) {
  .carousel-icon {
    font-size: 36px;
  }

  .carousel-title {
    font-size: 24px;
  }

  .carousel-subtitle {
    font-size: 14px;
  }

  .carousel-features {
    flex-direction: column;
    gap: 10px;
  }

  .feature-item {
    width: 100%;
    justify-content: center;
  }
}
</style>
