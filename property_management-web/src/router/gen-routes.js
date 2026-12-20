/* eslint-disable */
// 该文件由代码生成器自动维护，请勿手工编辑。
// 注册/删除菜单后会自动重建；要移除某个生成页面，请先删除表配置。
// 结构为三级：系统 → 业务域 → 页面，菜单树与路由共用同一套分组推导。
import Layout from '@/layout/index.vue'
import { h } from 'vue'
import { RouterView } from 'vue-router'
const GroupView = { name: 'GroupView', render: () => h(RouterView) }
export default [
  {
    path: '/property_management',
    component: Layout,
    meta: { title: '智慧物业管理系统', i18nKey: 'menu.property_management' },
    children: [
      {
        path: 'base',
        component: GroupView,
        meta: { title: '基础数据', i18nKey: 'menu.property_management.base' },
        children: [
          { path: 'property_company/list', name: 'PropertyCompany', component: () => import('@/views/property_company/index.vue'), meta: { title: '物业公司档案' } },
          { path: 'property_project/list', name: 'PropertyProject', component: () => import('@/views/property_project/index.vue'), meta: { title: '管理项目/小区' } },
          { path: 'property_building/list', name: 'PropertyBuilding', component: () => import('@/views/property_building/index.vue'), meta: { title: '楼栋档案' } },
          { path: 'property_house/list', name: 'PropertyHouse', component: () => import('@/views/property_house/index.vue'), meta: { title: '房屋档案' } },
          { path: 'property_parking/list', name: 'PropertyParking', component: () => import('@/views/property_parking/index.vue'), meta: { title: '车位档案' } },
          { path: 'property_resident/list', name: 'PropertyResident', component: () => import('@/views/property_resident/index.vue'), meta: { title: '住户档案' } },
          { path: 'property_staff/list', name: 'PropertyStaff', component: () => import('@/views/property_staff/index.vue'), meta: { title: '员工档案' } },
          { path: 'property_unit/list', name: 'PropertyUnit', component: () => import('@/views/property_unit/index.vue'), meta: { title: '单元档案' } }
        ]
      },
      {
        path: 'estate',
        component: GroupView,
        meta: { title: '房产资源', i18nKey: 'menu.property_management.estate' },
        children: [
          { path: 'property_house_ledger/list', name: 'PropertyHouseLedger', component: () => import('@/views/property_house_ledger/index.vue'), meta: { title: '房屋台账' } },
          { path: 'property_parking_ledger/list', name: 'PropertyParkingLedger', component: () => import('@/views/property_parking_ledger/index.vue'), meta: { title: '车位台账' } },
          { path: 'property_shop/list', name: 'PropertyShop', component: () => import('@/views/property_shop/index.vue'), meta: { title: '商铺台账' } },
          { path: 'property_lease_contract/list', name: 'PropertyLeaseContract', component: () => import('@/views/property_lease_contract/index.vue'), meta: { title: '租赁合同' } },
          { path: 'property_title_document/list', name: 'PropertyTitleDocument', component: () => import('@/views/property_title_document/index.vue'), meta: { title: '产权资料' } },
          { path: 'property_house_status/list', name: 'PropertyHouseStatus', component: () => import('@/views/property_house_status/index.vue'), meta: { title: '房源状态变更' } }
        ]
      },
      {
        path: 'owner',
        component: GroupView,
        meta: { title: '业主服务', i18nKey: 'menu.property_management.owner' },
        children: [
          { path: 'property_owner/list', name: 'PropertyOwner', component: () => import('@/views/property_owner/index.vue'), meta: { title: '业主档案' } },
          { path: 'property_family_member/list', name: 'PropertyFamilyMember', component: () => import('@/views/property_family_member/index.vue'), meta: { title: '家庭成员' } },
          { path: 'property_repair/list', name: 'PropertyRepair', component: () => import('@/views/property_repair/index.vue'), meta: { title: '业主报修' } },
          { path: 'property_complaint/list', name: 'PropertyComplaint', component: () => import('@/views/property_complaint/index.vue'), meta: { title: '投诉建议' } },
          { path: 'property_service_request/list', name: 'PropertyServiceRequest', component: () => import('@/views/property_service_request/index.vue'), meta: { title: '服务申请' } },
          { path: 'property_visitor/list', name: 'PropertyVisitor', component: () => import('@/views/property_visitor/index.vue'), meta: { title: '访客登记' } },
          { path: 'property_service_review/list', name: 'PropertyServiceReview', component: () => import('@/views/property_service_review/index.vue'), meta: { title: '服务评价' } }
        ]
      },
      {
        path: 'fee',
        component: GroupView,
        meta: { title: '收费管理', i18nKey: 'menu.property_management.fee' },
        children: [
          { path: 'property_arrears/list', name: 'PropertyArrears', component: () => import('@/views/property_arrears/index.vue'), meta: { title: '欠费催缴' } },
          { path: 'property_invoice/list', name: 'PropertyInvoice', component: () => import('@/views/property_invoice/index.vue'), meta: { title: '发票管理' } },
          { path: 'property_refund/list', name: 'PropertyRefund', component: () => import('@/views/property_refund/index.vue'), meta: { title: '退款管理' } },
          { path: 'property_fee_item/list', name: 'PropertyFeeItem', component: () => import('@/views/property_fee_item/index.vue'), meta: { title: '收费项目' } },
          { path: 'property_fee_standard/list', name: 'PropertyFeeStandard', component: () => import('@/views/property_fee_standard/index.vue'), meta: { title: '收费标准' } },
          { path: 'property_fee_bill/list', name: 'PropertyFeeBill', component: () => import('@/views/property_fee_bill/index.vue'), meta: { title: '物业费账单' } },
          { path: 'property_utility_bill/list', name: 'PropertyUtilityBill', component: () => import('@/views/property_utility_bill/index.vue'), meta: { title: '代收账单' } },
          { path: 'property_payment/list', name: 'PropertyPayment', component: () => import('@/views/property_payment/index.vue'), meta: { title: '收款记录' } }
        ]
      },
      {
        path: 'maintain',
        component: GroupView,
        meta: { title: '工程维保', i18nKey: 'menu.property_management.maintain' },
        children: [
          { path: 'property_equipment/list', name: 'PropertyEquipment', component: () => import('@/views/property_equipment/index.vue'), meta: { title: '设备台账' } },
          { path: 'property_equipment_category/list', name: 'PropertyEquipmentCategory', component: () => import('@/views/property_equipment_category/index.vue'), meta: { title: '设备分类' } },
          { path: 'property_maintenance_plan/list', name: 'PropertyMaintenancePlan', component: () => import('@/views/property_maintenance_plan/index.vue'), meta: { title: '维保计划' } },
          { path: 'property_maintenance_record/list', name: 'PropertyMaintenanceRecord', component: () => import('@/views/property_maintenance_record/index.vue'), meta: { title: '维保记录' } },
          { path: 'property_inspection/list', name: 'PropertyInspection', component: () => import('@/views/property_inspection/index.vue'), meta: { title: '巡检记录' } },
          { path: 'property_repair_order/list', name: 'PropertyRepairOrder', component: () => import('@/views/property_repair_order/index.vue'), meta: { title: '维修工单' } }
        ]
      },
      {
        path: 'security',
        component: GroupView,
        meta: { title: '秩序维护', i18nKey: 'menu.property_management.security' },
        children: [
          { path: 'property_access_control/list', name: 'PropertyAccessControl', component: () => import('@/views/property_access_control/index.vue'), meta: { title: '门禁管理' } },
          { path: 'property_abnormal_event/list', name: 'PropertyAbnormalEvent', component: () => import('@/views/property_abnormal_event/index.vue'), meta: { title: '异常事件' } },
          { path: 'property_patrol_route/list', name: 'PropertyPatrolRoute', component: () => import('@/views/property_patrol_route/index.vue'), meta: { title: '巡逻路线' } },
          { path: 'property_patrol_record/list', name: 'PropertyPatrolRecord', component: () => import('@/views/property_patrol_record/index.vue'), meta: { title: '巡逻记录' } },
          { path: 'property_vehicle_access/list', name: 'PropertyVehicleAccess', component: () => import('@/views/property_vehicle_access/index.vue'), meta: { title: '车辆出入' } }
        ]
      },
      {
        path: 'env',
        component: GroupView,
        meta: { title: '环境管理', i18nKey: 'menu.property_management.env' },
        children: [
          { path: 'property_cleaning_area/list', name: 'PropertyCleaningArea', component: () => import('@/views/property_cleaning_area/index.vue'), meta: { title: '保洁区域' } },
          { path: 'property_greening/list', name: 'PropertyGreening', component: () => import('@/views/property_greening/index.vue'), meta: { title: '绿化养护' } },
          { path: 'property_waste_collection/list', name: 'PropertyWasteCollection', component: () => import('@/views/property_waste_collection/index.vue'), meta: { title: '垃圾清运' } },
          { path: 'property_env_check/list', name: 'PropertyEnvCheck', component: () => import('@/views/property_env_check/index.vue'), meta: { title: '环境检查' } },
          { path: 'property_cleaning_task/list', name: 'PropertyCleaningTask', component: () => import('@/views/property_cleaning_task/index.vue'), meta: { title: '保洁任务' } }
        ]
      },
      {
        path: 'service',
        component: GroupView,
        meta: { title: '客服中心', i18nKey: 'menu.property_management.service' },
        children: [
          { path: 'property_call_record/list', name: 'PropertyCallRecord', component: () => import('@/views/property_call_record/index.vue'), meta: { title: '呼叫记录' } },
          { path: 'property_service_ticket/list', name: 'PropertyServiceTicket', component: () => import('@/views/property_service_ticket/index.vue'), meta: { title: '服务工单' } },
          { path: 'property_callback/list', name: 'PropertyCallback', component: () => import('@/views/property_callback/index.vue'), meta: { title: '回访记录' } },
          { path: 'property_notice/list', name: 'PropertyNotice', component: () => import('@/views/property_notice/index.vue'), meta: { title: '公告通知' } },
          { path: 'property_satisfaction/list', name: 'PropertySatisfaction', component: () => import('@/views/property_satisfaction/index.vue'), meta: { title: '满意度调查' } },
          { path: 'property_ticket_dispatch/list', name: 'PropertyTicketDispatch', component: () => import('@/views/property_ticket_dispatch/index.vue'), meta: { title: '工单分派' } }
        ]
      },
      {
        path: 'decoration',
        component: GroupView,
        meta: { title: '装修管理', i18nKey: 'menu.property_management.decoration' },
        children: [
          { path: 'property_decoration_apply/list', name: 'PropertyDecorationApply', component: () => import('@/views/property_decoration_apply/index.vue'), meta: { title: '装修申请' } },
          { path: 'property_decoration_inspect/list', name: 'PropertyDecorationInspect', component: () => import('@/views/property_decoration_inspect/index.vue'), meta: { title: '装修巡查' } },
          { path: 'property_decoration_accept/list', name: 'PropertyDecorationAccept', component: () => import('@/views/property_decoration_accept/index.vue'), meta: { title: '装修验收' } },
          { path: 'property_decoration_deposit/list', name: 'PropertyDecorationDeposit', component: () => import('@/views/property_decoration_deposit/index.vue'), meta: { title: '装修押金' } },
          { path: 'property_decoration_violation/list', name: 'PropertyDecorationViolation', component: () => import('@/views/property_decoration_violation/index.vue'), meta: { title: '违规记录' } }
        ]
      },
      {
        path: 'purchase',
        component: GroupView,
        meta: { title: '采购库存', i18nKey: 'menu.property_management.purchase' },
        children: [
          { path: 'property_material_category/list', name: 'PropertyMaterialCategory', component: () => import('@/views/property_material_category/index.vue'), meta: { title: '物资分类' } },
          { path: 'property_purchase_request/list', name: 'PropertyPurchaseRequest', component: () => import('@/views/property_purchase_request/index.vue'), meta: { title: '采购申请' } },
          { path: 'property_material_issue/list', name: 'PropertyMaterialIssue', component: () => import('@/views/property_material_issue/index.vue'), meta: { title: '领用记录' } },
          { path: 'property_purchase_order/list', name: 'PropertyPurchaseOrder', component: () => import('@/views/property_purchase_order/index.vue'), meta: { title: '采购订单' } },
          { path: 'property_supplier/list', name: 'PropertySupplier', component: () => import('@/views/property_supplier/index.vue'), meta: { title: '供应商' } },
          { path: 'property_material_stock/list', name: 'PropertyMaterialStock', component: () => import('@/views/property_material_stock/index.vue'), meta: { title: '物资库存' } }
        ]
      },
      {
        path: 'analysis',
        component: GroupView,
        meta: { title: '经营分析', i18nKey: 'menu.property_management.analysis' },
        children: [
          { path: 'property_data_board/list', name: 'PropertyDataBoard', component: () => import('@/views/property_data_board/index.vue'), meta: { title: '数据看板与报表' } },
          { path: 'property_ticket_stat/list', name: 'PropertyTicketStat', component: () => import('@/views/property_ticket_stat/index.vue'), meta: { title: '工单统计' } },
          { path: 'property_energy_stat/list', name: 'PropertyEnergyStat', component: () => import('@/views/property_energy_stat/index.vue'), meta: { title: '能耗统计' } },
          { path: 'property_asset_analysis/list', name: 'PropertyAssetAnalysis', component: () => import('@/views/property_asset_analysis/index.vue'), meta: { title: '资产分析' } },
          { path: 'property_business_dashboard/list', name: 'PropertyBusinessDashboard', component: () => import('@/views/property_business_dashboard/index.vue'), meta: { title: '经营看板' } },
          { path: 'property_performance/list', name: 'PropertyPerformance', component: () => import('@/views/property_performance/index.vue'), meta: { title: '绩效指标' } },
          { path: 'property_fee_stat/list', name: 'PropertyFeeStat', component: () => import('@/views/property_fee_stat/index.vue'), meta: { title: '收费统计' } },
          { path: 'property_satisfaction_stat/list', name: 'PropertySatisfactionStat', component: () => import('@/views/property_satisfaction_stat/index.vue'), meta: { title: '客户满意度' } }
        ]
      }
    ]
  }
]
