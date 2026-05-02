/**
 * 将后端返回的 formData 列表转为 { controlId: controlValue } 映射
 * 用于 FormRenderer 组件的 formData prop
 */
export function buildFormDataMap(formDataList) {
  if (!formDataList || !Array.isArray(formDataList)) return {}
  const map = {}
  formDataList.forEach(item => {
    if (item.controlId) {
      map[item.controlId] = item.controlValue
    }
  })
  return map
}
