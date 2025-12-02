## 修复Element Plus Radio组件的deprecated属性

### 问题分析
1. ElementPlusError: [el-radio] [API] label act as value is about to be deprecated in version 3.0.0, please use value instead
2. 错误位置：多个组件使用了el-radio和el-radio-button组件
3. 原因：使用了deprecated的label属性，应该使用value属性

### 修复方案

#### 1. 修复PathPlanningVisualize.vue
- **文件**: `e:\cursorWROKSPACE\Intelligent-Logistics-System-main\front\src\views\path-planning\PathPlanningVisualize.vue`
- **问题**: 使用了el-radio-button组件的label属性
- **修复**: 将label属性替换为value属性

#### 2. 修复MyOrders.vue
- **文件**: `e:\cursorWROKSPACE\Intelligent-Logistics-System-main\front\src\views\userHome\components\MyOrders.vue`
- **问题**: 使用了el-radio-button组件的label属性
- **修复**: 将label属性替换为value属性

#### 3. 修复EmployeeList.vue
- **文件**: `e:\cursorWROKSPACE\Intelligent-Logistics-System-main\front\src\views\employee\EmployeeList.vue`
- **问题**: 使用了el-radio组件的label属性
- **修复**: 将label属性替换为value属性

### 修复步骤
1. 首先修复PathPlanningVisualize.vue中的el-radio-button组件
2. 然后修复MyOrders.vue中的el-radio-button组件
3. 最后修复EmployeeList.vue中的el-radio组件

### 预期效果
- 不再出现"ElementPlusError: [el-radio] [API] label act as value is about to be deprecated in version 3.0.0"错误
- 所有radio组件能正常工作
- 管理端和用户端页面能正常加载和使用