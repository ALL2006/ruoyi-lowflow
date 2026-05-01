package com.lowflow.pojo.node;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.activiti.bpmn.model.EndEvent;
import org.activiti.bpmn.model.ExclusiveGateway;
import org.activiti.bpmn.model.FlowElement;
import org.activiti.bpmn.model.SequenceFlow;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @Title: ExclusiveNode
 * @Author：蔡晓峰
 * @Date：2023/11/26 14:16
 * @github：https://github.com/tsai996/lowflow-design
 * @gitee：https://gitee.com/cai_xiao_feng/lowflow-design
 * @description：独占分支
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ExclusiveNode extends BranchNode {


    @Override
    public List<FlowElement> convert(int depth) {
        checkDepth(depth);
        ArrayList<FlowElement> elements = new ArrayList<>();
        // 分支网关
        ExclusiveGateway exclusiveGateway = new ExclusiveGateway();
        exclusiveGateway.setId(this.getId());
        exclusiveGateway.setName(this.getName());
        elements.add(exclusiveGateway);
        List<ConditionNode> branches = this.getBranches();
        branches.stream()
                .filter(ConditionNode::getDef)
                .findFirst()
                .ifPresent(conditionNode -> {
                    exclusiveGateway.setDefaultFlow(conditionNode.getId());
                });
        // 确定汇聚目标
        String convergeTargetId;
        if (this.getNext() != null) {
            // 有后续节点：创建汇聚网关，分支汇聚后继续
            String mergeId = this.getId() + "_merge";
            ExclusiveGateway mergeGateway = new ExclusiveGateway();
            mergeGateway.setId(mergeId);
            elements.add(mergeGateway);
            convergeTargetId = mergeId;

            Node next = this.getNext();
            SequenceFlow mergeOutFlow = new SequenceFlow();
            mergeOutFlow.setId(mergeId + "-" + next.getId());
            mergeOutFlow.setSourceRef(mergeId);
            mergeOutFlow.setTargetRef(next.getId());
            elements.add(mergeOutFlow);

            next.setBranchId(this.getBranchId());
            elements.addAll(next.convert(depth + 1));
        } else if (this.getBranchId() != null && !this.getBranchId().isEmpty()) {
            // 嵌套排他网关：汇聚到父级的branchId
            convergeTargetId = this.getBranchId();
        } else {
            // 顶层排他网关无后续节点：创建汇聚网关 + 共享结束节点
            // 避免多个EndEvent导致BpmnAutoLayout NPE
            String mergeId = this.getId() + "_merge";
            String endId = this.getId() + "_end";

            ExclusiveGateway mergeGateway = new ExclusiveGateway();
            mergeGateway.setId(mergeId);
            elements.add(mergeGateway);

            EndEvent sharedEnd = new EndEvent();
            sharedEnd.setId(endId);
            sharedEnd.setName("结束");
            elements.add(sharedEnd);

            SequenceFlow mergeToEnd = new SequenceFlow();
            mergeToEnd.setId(mergeId + "-" + endId);
            mergeToEnd.setSourceRef(mergeId);
            mergeToEnd.setTargetRef(endId);
            elements.add(mergeToEnd);

            convergeTargetId = mergeId;
        }
        // 处理分支
        if (!CollectionUtils.isEmpty(branches)) {
            for (Node branch : branches) {
                // 条件节点的pid可能为null，确保sourceRef指向网关
                if (branch.getPid() == null) {
                    branch.setPid(this.getId());
                }
                branch.setBranchId(convergeTargetId);
                // 始终去掉分支链末尾的end节点（分支应汇聚到统一目标）
                removeBranchEndNodes(branch);
                elements.addAll(branch.convert(depth + 1));
            }
        }
        return elements;
    }

    /**
     * 遍历分支链，移除末尾的end节点，
     * 使最后一个非end节点通过branchId机制连到汇聚网关。
     */
    private void removeBranchEndNodes(Node node) {
        if (node == null) return;
        Node current = node;
        while (current != null) {
            Node child = current.getNext();
            if (child == null) break;
            if (child instanceof EndNode) {
                current.setNext(null);
                break;
            }
            current = child;
        }
    }
}
