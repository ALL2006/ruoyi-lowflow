<template>
  <div class="app-container task-container">

    <el-table v-loading="loading" :data="taskList" class="task-table">
      <el-table-column label="流程名称" align="center" prop="instanceName" min-width="140" />
      <el-table-column label="任务节点" align="center" prop="name" min-width="120" />
      <el-table-column label="任务状态" align="center" prop="status" width="100">
        <template slot-scope="scope">
          <el-tag size="small" :type="taskStatusType(scope.row.status)">{{ taskStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="办理人" align="center" prop="assignee" min-width="100" />
      <el-table-column label="创建时间" align="center" prop="createdDate" width="160" />

      <el-table-column label="操作" align="center" width="100" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="examineAndApprove(scope.row)"
            v-hasPermi="['task:edit']"
          >审批
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && taskList.length === 0" description="暂无待办任务" />

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 审批对话框 -->
    <el-dialog :title="title" :visible.sync="open" v-if="open" width="700px" append-to-body class="approval-dialog">
      <!-- 动态流程：显示申请人填写的表单 -->
      <template v-if="showDynamicForm">
        <div class="section-header">
          <i class="el-icon-document"></i>
          <span>申请表单</span>
        </div>
        <form-renderer
          ref="dynamicFormRenderer"
          :formJson="dynamicFormJson"
          :formData="dynamicFormData"
          :fieldPermissions="dynamicFieldPermissions"
          mode="readonly"
        />
      </template>

      <!-- 遗留流程：leave 历史表单 -->
      <leaveHistoryForm :businessKey="businessKey" v-if="'leave'===definitionKey && !showDynamicForm"/>

      <!-- 审批意见表单 -->
      <template v-if="form.formData.length > 0">
        <div class="section-header">
          <i class="el-icon-edit-outline"></i>
          <span>审批表单</span>
        </div>
        <el-form :model="form" ref="form" label-width="100px">
          <el-form-item
            v-for="(domain, index) in form.formData"
            :label="domain.controlLable"
            :key="index"
          >
            <el-radio-group v-model="domain.controlValue" v-if="'radio'===domain.controlType">
              <el-radio v-for="(defaults,indexd) in domain.controlDefault.split('--__--')"
                        :label=indexd
                        :key="indexd"
              >{{defaults}}
              </el-radio>
            </el-radio-group>
            <el-input type="textarea" v-model="domain.controlValue" v-if="'textarea'===domain.controlType"></el-input>
          </el-form-item>
        </el-form>
      </template>

      <div class="section-header">
        <i class="el-icon-chat-line-square"></i>
        <span>审批意见</span>
      </div>
      <el-input
        type="textarea"
        v-model="approvalComment"
        placeholder="请输入审批意见"
        :rows="3"
        maxlength="500"
        show-word-limit
      />

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" icon="el-icon-check" @click="submitForm('approve')">通 过</el-button>
        <el-button type="warning" icon="el-icon-refresh-left" @click="openRejectDialog">退 回</el-button>
        <el-button type="info" icon="el-icon-right" @click="openTransferDialog">转 办</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 退回对话框 -->
    <el-dialog title="退回任务" :visible.sync="rejectOpen" width="500px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="退回目标">
          <el-radio-group v-model="rejectTarget">
            <el-radio label="previous">退回到上一步</el-radio>
            <el-radio label="start">退回到发起人</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="退回理由">
          <el-input type="textarea" v-model="rejectComment" placeholder="请输入退回理由" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="danger" @click="submitReject">确认退回</el-button>
        <el-button @click="rejectOpen = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 转办对话框 -->
    <el-dialog title="转办任务" :visible.sync="transferOpen" width="500px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="转办给">
          <el-select v-model="transferTarget" placeholder="请选择用户" filterable style="width: 100%">
            <el-option v-for="u in userList" :key="u.userId" :label="u.nickName + '(' + u.userName + ')'" :value="String(u.userId)" />
          </el-select>
        </el-form-item>
        <el-form-item label="转办理由">
          <el-input type="textarea" v-model="transferComment" placeholder="请输入转办理由" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitTransfer">确认转办</el-button>
        <el-button @click="transferOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>

  import {listTask, formDataShow, formDataSave, approveTask, rejectTask, transferTask, listUsers, getStartFormData} from "@/api/activiti/task";
  import leaveHistoryForm from "@/views/workflow/leave/leaveHistoryForm";
  import FormRenderer from '@/components/FormRenderer'
  import { buildFormDataMap } from '@/utils/formData'

  export default {
    name: "TaskList",
    components: {leaveHistoryForm, FormRenderer},
    data() {
      return {
        id:'',
        definitionKey: '',
        businessKey: '',
        loading: true,
        ids: [],
        single: true,
        multiple: true,
        showSearch: true,
        total: 0,
        taskList: [],
        title: "",
        open: false,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
        },
        form: {
          formData:[]
        },
        approvalComment: '',
        rules: {},
        // 动态表单相关
        showDynamicForm: false,
        dynamicFormJson: '',
        dynamicFormData: {},
        dynamicFieldPermissions: {},
        // 退回相关
        rejectOpen: false,
        rejectComment: '',
        rejectTarget: 'previous',
        // 转办相关
        transferOpen: false,
        transferTarget: '',
        transferComment: '',
        userList: []
      };
    },
    created() {
      this.getList();
    },
    methods: {
      taskStatusText(status) {
        const map = { '已完成': '已完成', '待办理': '待办理', '进行中': '进行中', 'completed': '已完成', 'pending': '待办理', 'running': '进行中' }
        return map[status] || status || '待办理'
      },
      taskStatusType(status) {
        const map = { '已完成': 'success', 'completed': 'success', '待办理': 'warning', 'pending': 'warning', '进行中': '', 'running': '' }
        return map[status] || 'info'
      },
      /** 查询请假列表 */
      getList() {
        this.loading = true;
        listTask(this.queryParams).then(response => {
          this.taskList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },

      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.definitionKey = '';
        this.businessKey = '';
        this.form = { formData: [] };
        this.approvalComment = '';
        this.showDynamicForm = false;
        this.dynamicFormJson = '';
        this.dynamicFormData = {};
        this.dynamicFieldPermissions = {};
        this.resetForm("form");
      },

      /** 审批按钮操作 */
      examineAndApprove(row) {
        this.reset();
        this.definitionKey = row.definitionKey;
        this.businessKey = row.businessKey;
        this.id = row.id;

        // 先尝试获取动态表单数据
        getStartFormData(row.id).then(startRes => {
          if (startRes.data && startRes.data.formJson) {
            // 动态流程：用 FormRenderer 显示申请表单
            this.dynamicFormJson = startRes.data.formJson;
            this.dynamicFormData = buildFormDataMap(startRes.data.formData);
            this.dynamicFieldPermissions = startRes.data.fieldPermissions || {};
            this.showDynamicForm = true;
            // 仍需获取审批意见表单
            this.loadApprovalForm(row.id);
          } else {
            // 遗留流程：走原有逻辑
            this.showDynamicForm = false;
            this.loadApprovalForm(row.id);
          }
        }).catch(() => {
          // 获取失败，走原有逻辑
          this.showDynamicForm = false;
          this.loadApprovalForm(row.id);
        });
      },

      /** 加载审批意见表单（BPMN FormProperty，后端格式：id--__!!type--__!!label--__!!isParam--__!!defaults） */
      loadApprovalForm(taskId) {
        formDataShow(taskId).then(response => {
          const datas = response.data;
          if (!Array.isArray(datas)) {
            this.form.formData = [];
            this.open = true;
            this.title = "审批";
            return;
          }
          const formData = [];
          for (let i = 0; i < datas.length; i++) {
            if (typeof datas[i] !== 'string') continue;
            const strings = datas[i].split('--__!!');
            if (strings.length < 3) continue;
            let controlValue = null;
            let controlDefault = null;
            if (strings[1] === 'radio') {
              controlValue = 0;
              controlDefault = strings[4] || '';
            }
            formData.push({
              controlId: strings[0] || '',
              controlType: strings[1] || '',
              controlLable: strings[2] || '',
              controlIsParam: strings[3] || '',
              controlValue: controlValue,
              controlDefault: controlDefault
            });
          }
          this.form.formData = formData;
          this.open = true;
          this.title = "审批";
        });
      },

      /** 提交按钮 */
      submitForm(action) {
        approveTask(this.id, {
          comment: this.approvalComment,
          action: action,
          formData: this.form.formData
        }).then(response => {
          this.msgSuccess(action === 'approve' ? '审批通过' : '已驳回');
          this.open = false;
          this.getList();
        });
      },

      /** 打开退回对话框 */
      openRejectDialog() {
        this.rejectComment = '';
        this.rejectTarget = 'previous';
        this.rejectOpen = true;
      },

      /** 提交退回 */
      submitReject() {
        rejectTask(this.id, {
          comment: this.rejectComment,
          target: this.rejectTarget
        }).then(response => {
          this.msgSuccess("退回成功");
          this.rejectOpen = false;
          this.open = false;
          this.getList();
        });
      },

      /** 打开转办对话框 */
      openTransferDialog() {
        this.transferTarget = '';
        this.transferComment = '';
        this.transferOpen = true;
        if (this.userList.length === 0) {
          listUsers().then(res => {
            this.userList = res.data || [];
          }).catch(() => {});
        }
      },

      /** 提交转办 */
      submitTransfer() {
        if (!this.transferTarget) {
          this.msgWarning("请选择转办目标用户");
          return;
        }
        transferTask(this.id, {
          targetUserId: this.transferTarget,
          comment: this.transferComment
        }).then(response => {
          this.msgSuccess("转办成功");
          this.transferOpen = false;
          this.open = false;
          this.getList();
        });
      },
    }
  };
</script>

<style scoped>
.task-container {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 20px 0 12px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.section-header:first-child {
  margin-top: 0;
}
.section-header i {
  color: #1890ff;
  font-size: 16px;
}
</style>
