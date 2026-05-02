<template>
  <el-row :gutter="20" class="panel-group">
    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('newVisitis')">
        <div class="card-panel-inner">
          <div class="card-panel-icon-wrapper icon-people">
            <svg-icon icon-class="peoples" class-name="card-panel-icon" />
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">访客</div>
            <count-to :start-val="0" :end-val="102400" :duration="2600" class="card-panel-num" />
          </div>
        </div>
      </div>
    </el-col>
    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('messages')">
        <div class="card-panel-inner">
          <div class="card-panel-icon-wrapper icon-message">
            <svg-icon icon-class="message" class-name="card-panel-icon" />
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">消息</div>
            <count-to :start-val="0" :end-val="81212" :duration="3000" class="card-panel-num" />
          </div>
        </div>
      </div>
    </el-col>
    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('purchases')">
        <div class="card-panel-inner">
          <div class="card-panel-icon-wrapper icon-money">
            <svg-icon icon-class="money" class-name="card-panel-icon" />
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">金额</div>
            <count-to :start-val="0" :end-val="9280" :duration="3200" class="card-panel-num" />
          </div>
        </div>
      </div>
    </el-col>
    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('shoppings')">
        <div class="card-panel-inner">
          <div class="card-panel-icon-wrapper icon-shopping">
            <svg-icon icon-class="shopping" class-name="card-panel-icon" />
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">订单</div>
            <count-to :start-val="0" :end-val="13600" :duration="3600" class="card-panel-num" />
          </div>
        </div>
      </div>
    </el-col>
  </el-row>
</template>

<script>
  import CountTo from 'vue-count-to'

  export default {
    components: {
      CountTo
    },
    methods: {
      handleSetLineChartData(type) {
        this.$emit('handleSetLineChartData', type)
      }
    }
  }
</script>

<style lang="scss" scoped>
  .panel-group {
    .card-panel-col {
      margin-bottom: 20px;
    }

    .card-panel {
      cursor: pointer;
      position: relative;
      overflow: hidden;
      border-radius: 10px;
      background: #fff;
      box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);

        .icon-people { background: linear-gradient(135deg, #40c9c6, #36d7d3); }
        .icon-message { background: linear-gradient(135deg, #36a3f7, #5bb8ff); }
        .icon-money { background: linear-gradient(135deg, #f4516c, #f7818f); }
        .icon-shopping { background: linear-gradient(135deg, #34bfa3, #4dd4b8); }

        .card-panel-icon-wrapper {
          color: #fff;
        }
      }

      .card-panel-inner {
        display: flex;
        align-items: center;
        padding: 24px 20px;
      }

      .icon-people {
        color: #40c9c6;
        background: rgba(64, 201, 198, 0.1);
      }

      .icon-message {
        color: #36a3f7;
        background: rgba(54, 163, 247, 0.1);
      }

      .icon-money {
        color: #f4516c;
        background: rgba(244, 81, 108, 0.1);
      }

      .icon-shopping {
        color: #34bfa3;
        background: rgba(52, 191, 163, 0.1);
      }

      .card-panel-icon-wrapper {
        width: 56px;
        height: 56px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 12px;
        flex-shrink: 0;
        transition: all 0.3s ease;
      }

      .card-panel-icon {
        font-size: 28px;
      }

      .card-panel-description {
        flex: 1;
        margin-left: 18px;

        .card-panel-text {
          line-height: 1;
          color: #909399;
          font-size: 14px;
          margin-bottom: 8px;
          font-weight: 400;
        }

        .card-panel-num {
          font-size: 24px;
          font-weight: 600;
          color: #303133;
        }
      }
    }
  }

  @media (max-width: 550px) {
    .card-panel-icon-wrapper {
      width: 100% !important;
      height: 80px !important;
      border-radius: 0 !important;

      .svg-icon {
        font-size: 36px !important;
      }
    }
    .card-panel-description {
      display: none;
    }
  }
</style>
