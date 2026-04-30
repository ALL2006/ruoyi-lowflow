<template>
  <div class="app-container">

    <el-table v-loading="loading" :data="taskList">
      <el-table-column label="流程名称" align="center" prop="instanceName"/>
      <el-table-column label="任务节点名称" align="center" prop="name"/>
      <el-table-column label="任务状态" align="center" prop="status"/>
      <el-table-column label="办理人" align="center" prop="assignee"/>
      <el-table-column label="创建时间" align="center" prop="createdDate"/>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="examineAndApprove(scope.row)"
            v-hasPermi="['workflow:leave:edit']"
          >审批
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 审批对话框 -->
    <el-dialog :title="title" :visible.sync="open" v-if="open" width="700px" append-to-body>
      <!-- 动态流程：显示申请人填写的表单 -->
      <template v-if="showDynamicForm">
        <h4 style="margin-top: 0">申请表单</h4>
        <form-renderer
          ref="dynamicFormRenderer"
          :formJson="dynamicFormJson"
          :formData="dynamicFormData"
          mode="readonly"
        />
        <el-divider />
      </template>

      <!-- 遗留流程：leave 历史表单 -->
      <leaveHistoryForm :businessKey="businessKey" v-if="'leave'===definitionKey && !showDynamicForm"/>

      <!-- 审批意见表单 -->
      <h4>审批表单</h4>
      <el-form :model="form" ref="form" label-width="100px" class="demo-dynamic">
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
          <el-input type="textarea" v-model="domain.controlValue" v-if="'textarea'===domain.controlType"
          ></el-input>
        </el-form-item>
      </el-form>

      <h4>审批意见</h4>
      <el-input
        type="textarea"
        v-model="approvalComment"
        placeholder="请输入审批意见"
        :rows="3"
        maxlength="500"
        show-word-limit
      />

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm('approve')">通 过</el-button>
        <el-button type="warning" @click="openRejectDialog">退 回</el-button>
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
    </el-dialog>
  </div>
</template>

<script>

  import {listTask, formDataShow, formDataSave, approveTask, rejectTask, getStartFormData} from "@/api/activiti/task";
  import leaveHistoryForm from "@/views/workflow/leave/leaveHistoryForm";
  import FormRenderer from '@/components/FormRenderer'

  export default {
    name: "Leave",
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
        // 退回相关
        rejectOpen: false,
        rejectComment: '',
        rejectTarget: 'previous'
      };
    },
    created() {
      this.getList();
    },
    methods: {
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
            this.dynamicFormData = this.buildFormDataMap(startRes.data.formData);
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

      /** 加载审批意见表单（BPMN FormProperty） */
      loadApprovalForm(taskId) {
        formDataShow(taskId).then(response => {
          let datas = response.data;
          let formData = [];
          for (let i = 0; i < datas.length; i++) {
            let strings = datas[i].split('--__!!');
            let controlValue = null;
            let controlDefault = null;
            switch (strings[1]) {
              case 'radio':
                controlValue = 0;
                controlDefault = strings[4];
                break;
            }
            formData.push({
              controlId: strings[0],
              controlType: strings[1],
              controlLable: strings[2],
              controlIsParam: strings[3],
              controlValue: controlValue,
              controlDefault: controlDefault
            });
          }
          this.form.formData = formData;
          this.open = true;
          this.title = "审批";
        });
      },

      /** 将 act_workflow_formdata 列表转为 {vModel: value} 映射 */
      buildFormDataMap(formDataList) {
        if (!formDataList || !Array.isArray(formDataList)) return {};
        const map = {};
        formDataList.forEach(item => {
          if (item.controlId) {
            map[item.controlId] = item.controlValue;
          }
        });
        return map;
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
    }
  };
</script>
