/**
 * 物模型属性控件辅助：根据 dataType / enumValues 推断控件类型与默认值
 * 供 指令下发(平台→设备) 与 数据上报(设备→平台) 的属性输入共用
 */

// 解析枚举值 JSON -> [{label, value}]，非法或空返回 null
export function parseEnum(enumValues) {
  if (!enumValues) return null
  try {
    const arr = JSON.parse(enumValues)
    return Array.isArray(arr) && arr.length > 0 ? arr : null
  } catch {
    return null
  }
}

// 控件类型：enum / numeric / bool / text
export function controlType(property) {
  if (parseEnum(property.enumValues)) return 'enum'
  const dt = (property.dataType || '').toLowerCase()
  if (['int', 'float', 'double', 'decimal'].includes(dt)) return 'numeric'
  if (dt === 'bool') return 'bool'
  return 'text'
}

// 按 DP 类型返回可用操作符（供场景触发/条件选择）
export function operatorsFor(property) {
  const t = controlType(property)
  if (t === 'numeric') {
    return [
      { value: '>', label: '大于' },
      { value: '>=', label: '大于等于' },
      { value: '<', label: '小于' },
      { value: '<=', label: '小于等于' },
      { value: '==', label: '等于' },
      { value: '!=', label: '不等于' }
    ]
  }
  if (t === 'bool') {
    return [{ value: '==', label: '等于' }]
  }
  // enum / text
  return [
    { value: '==', label: '等于' },
    { value: '!=', label: '不等于' }
  ]
}

// 属性的初始默认值
export function defaultValueFor(property) {
  const t = controlType(property)
  const def = property.defaultValue
  if (t === 'numeric') {
    return def != null && def !== '' ? Number(def) : (property.min ?? 0)
  }
  if (t === 'bool') {
    return def === 'true' || def === '1' || def === true
  }
  if (t === 'enum') {
    const opts = parseEnum(property.enumValues)
    return def != null && def !== '' ? def : opts[0].value
  }
  return def ?? ''
}
