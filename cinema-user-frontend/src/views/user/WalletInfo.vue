<template>
  <div class="wallet-container">
    <div class="wallet-header">
      <h2>我的钱包</h2>
    </div>
    <div class="wallet-balance">
      <p>当前余额：￥{{ walletBalance }}</p>
    </div>
    <!-- 新增显示积分的部分 -->
    <div class="points-balance">
      <p>当前积分：{{ memberPoints }}</p>
    </div>
    <div class="operation-buttons">
      <el-button type="primary" @click="showRechargeDialog = true">充值</el-button>

    </div>

    <!-- 充值对话框 -->
    <el-dialog title="充值" :visible.sync="showRechargeDialog" width="30%">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="充值金额">
          <el-input v-model="rechargeForm.amount" type="number" placeholder="请输入充值金额"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
                <el-button @click="showRechargeDialog = false">取 消</el-button>
                <el-button type="primary" @click="recharge">确 定</el-button>
            </span>
    </el-dialog>


  </div>
</template>

<script>
import axios from 'axios';
import moment from'moment';
import { MessageBox } from 'element-ui';

export default {
  name: "Wallet",
  data() {
    return {
      memberPoints:0,
      walletBalance: 0,
      transactionList: [],
      showRechargeDialog: false,
      showWithdrawDialog: false,
      rechargeForm: {
        amount: 0
      },
      userId: null
    };
  },
  created() {
    this.getUser();
  },
  methods: {
    // 获取登录用户信息中的用户ID
    getUser() {
      const loginUser = window.sessionStorage.getItem('loginUser');
      if (loginUser) {
        const user = JSON.parse(loginUser);
        if (user.userId) {
          this.userId = user.userId;
          //获取积分
          this.getPoints();
          // 获取钱包余额和交易记录
          this.getWalletBalance();
        } else {
          MessageBox.alert('用户信息异常，无法获取用户ID', '提示', {
            confirmButtonText: '确定'
          });
        }
      } else {
        MessageBox.alert('请先登录', '提示', {
            confirmButtonText: '确定'
          });
      }
    },
    //获取积分
    getPoints() {
      if (!this.userId) {
        return;
      }
      axios.defaults.headers.get["Token"] = window.sessionStorage.getItem('token');
      axios.get(`http://localhost:9231/sysUser/getpoints/${this.userId}`)
        .then(response => {
          if (response.data.code === 200) {
            this.memberPoints= response.data.data;
          } else {
            this.$message.error(response.data.msg);
          }
        })
        .catch(error => {
          console.error('获取积分出错', error);
          this.$message.error('获取积分时出现错误，请稍后再试');
        });
    },
    // 获取钱包余额
    getWalletBalance() {
      if (!this.userId) {
        return;
      }
      axios.defaults.headers.get["Token"] = window.sessionStorage.getItem('token');
      axios.get(`http://localhost:9231/sysUser/balance/${this.userId}`)
       .then(response => {
          if (response.data.code === 200) {
            this.walletBalance = response.data.data;
          } else {
            this.$message.error(response.data.msg);
          }
        })
       .catch(error => {
          console.error('获取余额出错', error);
          this.$message.error('获取余额时出现错误，请稍后再试');
        });
    },
    // 充值方法
    recharge() {
      const amount = this.rechargeForm.amount;
      if (amount <= 0) {
        this.$message.warning('请输入正确的充值金额');
        return;
      }
      if (!this.userId) {
        return;
      }
      axios.defaults.headers.post["Token"] = window.sessionStorage.getItem('token');
      axios.defaults.headers.post['Content-Type'] = 'application/json';
      axios.post('http://localhost:9231/sysUser/recharge/' + this.userId, {
          amount: this.rechargeForm.amount
      })
        .then(response => {
          if (response.data.code === 200) {
            this.$message.success('充值成功');
            this.getWalletBalance();
            this.showRechargeDialog = false;
            this.rechargeForm.amount = 0;
          } else {
            this.$message.error(response.data.msg);
          }
        })
        .catch(error => {
          console.error('充值出错', error);
          this.$message.error('充值时出现错误，请稍后再试');
        });
    }

  }
};
</script>

<style scoped>
.wallet-container {
  width: 600px;
  margin: 0 auto;
  padding: 20px;
  background-color: white;
  border-radius: 5px;
  box-shadow: 0 0 5px rgba(0, 0, 0, 0.1);
}

.wallet-header {
  text-align: center;
  margin-bottom: 20px;
}

.wallet-balance {
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: bold;
}

.operation-buttons {
  margin-bottom: 20px;
  text-align: center;
}


.points-balance {
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: bold;
}
</style>
