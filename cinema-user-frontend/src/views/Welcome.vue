<!--
 * 欢迎页面
 *
-->
<template>
  <el-container>
    <el-header>
      <div class="header-inner">
        <a href="/welcome" style="text-decoration: none;">

          <div style="color: #efe8e8; font-size: 26px;margin-top: 20px;">
<!--            <img style="height: 30px; margin-bottom: -5px;" src="../assets/homeLogo.jpg">-->
            <span style="color: white;font-weight: bold;">SSECINEMA</span>
          </div>
        </a>
        <el-menu
          :default-active="activeUrl"
          class="nav-menu"
          mode="horizontal"
          :router="true"
          active-text-color="#ffffff"
          text-color="#ffffff">

          <el-menu-item :index="item.path" v-for="item in menuList" :key="item.id">{{item.name}}</el-menu-item>
        </el-menu>
        <div class="searchContainer">
          <el-input v-model="kw" class="searchBar" placeholder="搜索电影"></el-input>
          <el-button id="searchBtn" icon="iconfont el-icon-search"  circle @click="search"></el-button>
        </div>
        <el-dropdown @command="handleCommand">
          <span class="el-dropdown-link">
            <el-avatar :src="url" :size="50">{{url === '' || url === null ? 'user': ''}}</el-avatar>
            <i class="el-icon-arrow-down el-icon--right icon-arrow"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="userMenu" v-if="isToken">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" v-if="isToken">退出</el-dropdown-item>
            <el-dropdown-item command="login" v-if="!isToken">登录</el-dropdown-item>
            <el-dropdown-item command="register" v-if="!isToken">注册账号</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-button class="punch-card-btn" icon="el-icon-clock" @click="handlePunchCard">打卡</el-button>
      </div>
    </el-header>
    <el-main>
      <router-view></router-view>
    </el-main>
    <el-footer>
      <div class="footer-mini"></div>
      <div class="footer" style="padding-bottom: 15px;">

      </div>
      <el-backtop></el-backtop>
    </el-footer>
  </el-container>
</template>

<script>
export default {
  name: "Welcome",
  data() {
    return {
      isToken: '',
      cinemaInfo: '',
      url: '',
      activeUrl: this.$route.path.substring(0, this.$route.path.indexOf('/', 1) === -1 ? this.$route.path.length : this.$route.path.indexOf('/', 1)),
      menuList: [
        {
          id: 1,
          name: '首页',
          path: '/home'
        },
        {
          id: 2,
          name: '影片',
          path: '/movie'
        },
        {
          id: 3,
          name: '榜单',
          path: '/rankingList'
        },
        {
          id: 4,
          name: '关于',
          path: '/aboutUs'
        }
      ],
      kw: ''
    }
  },
  created() {
    this.getCinemaInfo()
    this.isToken = window.sessionStorage.getItem("token")
    try {
      const loginUser = window.sessionStorage.getItem('loginUser')
      if (loginUser) {
        const userInfo = JSON.parse(loginUser)
        if (userInfo && userInfo.userPicture) {
          const picture = JSON.parse(userInfo.userPicture)
          if (picture && picture.length > 0) {
            this.url = this.global.base + picture[0]
          }
        }
      }
    } catch (e) {
      console.error('Error loading user picture:', e)
    }
  },
  watch: {
    '$route'() {
      this.activeUrl = this.$route.path.substring(0, this.$route.path.indexOf('/', 1) === -1 ? this.$route.path.length : this.$route.path.indexOf('/', 1))
    }
  },
  methods: {
    async getCinemaInfo() {
      const _this = this
      await axios.get('sysCinema').then(resp => {
        _this.cinemaInfo = resp.data.data
      })
    },
    handleSelect(key, keyPath) {
      console.log(key, keyPath);
    },
    search() {
      let tmp = this.kw
      this.$router.push('/search/searchMovie?kw=' + tmp)
      this.kw = ''
    },
    async handleCommand(command) {
      if (command === 'logout') {
        window.sessionStorage.clear();
        return this.$router.push('/login')
      }
      this.$router.push('/' + command)
    },
    toWelcome() {
      this.$router.push('/welcome')
    },
// 添加打卡按钮的点击事件处理函数
    async handlePunchCard() {
      // 获取token，校验登录
      const token = window.sessionStorage.getItem("token");
      if (!token) {
        this.$alert("抱歉！打卡前，请先登录", "提交打卡异常通知", {
          confirmButtonText: "我知道了",
          callback: (action) => {
            this.$router.push("/login");
          },
        });
        return;
      }

      const userId = JSON.parse(window.sessionStorage.getItem('loginUser')).userId;

      // 调用后端接口检查是否已经打卡
      const responseCheckIn = await axios.get(`/sysUser/getLastCheckInTime/${userId}`);
      if (responseCheckIn.data.code === 200) {
        const lastCheckInTime = responseCheckIn.data.data;
        if (lastCheckInTime) {
          const currentDate = new Date();
          const lastCheckInDate = new Date(lastCheckInTime);
          // 比较日期部分（忽略时间部分），判断是否是同一天
          if (
            currentDate.toISOString().split('T')[0] ===
            lastCheckInDate.toISOString().split('T')[0]
          ) {
            this.$message.warning("今天已经打过卡了,明天再来~");
            return;
          }
        }
      }

      // 调用后端接口增加积分
      const responseAddPoints = await axios.post(`/sysUser/addPoints/${userId}`, {
        amount: 10
      });

      if (responseAddPoints.data.code === 200) {
        // 积分增加成功，记录打卡时间
        const responseRecordTime = await axios.post(`/sysUser/recordCheckInTime/${userId}`, {});
        if (responseRecordTime.data.code === 200) {
          this.$message.success('积分增加成功，打卡记录成功');
        } else {
          this.$message.error(responseRecordTime.data.msg || '打卡记录失败');
        }
      } else {
        this.$message.error(responseAddPoints.data.msg || '积分增加失败');
      }
    }
  }

}
</script>

<style scoped>
.header-inner{
  width: 75%;
  margin: 0 12.5%;
  display: flex;
}

.logo{
  height: 80px;
  width: 200px;
}

/* 导航栏样式 */
.el-header {
  height: 80px !important;
  background-color: #92adbf;
  border-bottom: none; /* 移除底部边框 */
}

/* 导航菜单容器样式 */
.nav-menu {
  background-color: transparent; /* 透明背景 */
  display: flex; /* 使用flex布局 */
  justify-content: space-around; /* 使子元素（导航项）均匀分布 */
  align-items: center; /* 垂直居中 */
  width: 80%; /* 使容器宽度占满父元素 */
  border-bottom: 0px solid #eee !important; /* 移除下边框 */
  height: 60px;
  margin: 0; /* 移除外边距 */
}

/* 导航项样式 */
.el-menu-item {
  font-size: 20px;
  background-color: transparent; /* 去除背景色 */
  border: none; /* 去除边框 */
  margin: 0; /* 移除默认的内外边距 */
  border-radius: 5px; /* 设置圆角 */
  transition: background-color 0.3s; /* 平滑过渡背景色变化 */
}

/* 导航项悬停效果 */
.el-menu-item:hover {
  color: #ffffff !important; /* 文字颜色 */
  background-color: #bec2ca !important; /* 背景色 */
  border-radius: 5px; /* 圆角 */
}
.el-menu-item.is-active {
  background-color: #92adbf !important;
}
.searchContainer{
  padding: 20px 0;
  display: flex;
}

.searchBar >>> input{
  border-radius: 50px;
}

#searchBtn{
  margin: 0; /* 移除默认的内外边距 */
  background-color: #92adbf !important;
  transform: translate(-100%, 0);
}

.el-dropdown-link{
  width: 70px;
  margin: 15px 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.punch-card-btn {
  margin-top: 25px;
  margin-left: 10px;
  background-color: #FFD700 !important; /* 设置按钮背景颜色为黄色 */
  border-color: #FFD700 !important; /* 设置按钮边框颜色为黄色 */
  height: 30px !important; /* 设置按钮高度减小 */
  line-height: 30px !important; /* 调整行高以垂直居中 */
  padding: 0 15px !important; /* 调整按钮内边距 */
  border-radius: 15px !important; /* 设置按钮圆角 */
}
</style>
