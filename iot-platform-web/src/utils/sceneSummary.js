/**
 * 场景联动摘要文案工具：把 触发/条件/动作 对象转成中文可读文案。
 * 依赖对象中携带的展示字段 deviceName / identifierName / unit（编辑器保存时写入）。
 */

const OPERATOR_LABELS = {
  '>': '大于',
  '>=': '大于等于',
  '<': '小于',
  '<=': '小于等于',
  '==': '等于',
  '!=': '不等于'
}

export function operatorLabel(op) {
  return OPERATOR_LABELS[op] || op || '等于'
}

// 触发条件 → 文案：如「温湿度传感器 温度 大于 30℃」
export function triggerText(t) {
  if (!t) return ''
  const dev = t.deviceName || t.deviceId || '设备'
  const prop = t.identifierName || t.identifier || ''
  const unit = t.unit || ''
  return `${dev} ${prop} ${operatorLabel(t.operator)} ${formatValue(t.value)}${unit}`.trim()
}

// 生效条件 → 文案
export function conditionText(c) {
  if (!c) return ''
  if (c.type === 'TIME_RANGE') {
    return `时间段 ${c.timeStart || ''}-${c.timeEnd || ''}`
  }
  const dev = c.deviceName || c.deviceId || '设备'
  const prop = c.identifierName || c.identifier || ''
  const unit = c.unit || ''
  return `${dev} ${prop} ${operatorLabel(c.operator)} ${formatValue(c.value)}${unit}`.trim()
}

// 执行动作 → 文案
export function actionText(a) {
  if (!a) return ''
  if (a.type === 'DELAY') {
    return `延时 ${a.delaySeconds || 0} 秒`
  }
  if (a.type === 'NOTIFY') {
    return `发送通知「${a.config?.title || '场景通知'}」`
  }
  if (a.type === 'ALARM') {
    return `创建告警「${a.config?.title || '场景告警'}」`
  }
  // DEVICE_CONTROL
  const dev = a.deviceName || a.deviceId || '设备'
  const prop = a.identifierName || a.identifier || ''
  const unit = a.unit || ''
  return `${dev} ${prop} 设为 ${formatValue(a.value)}${unit}`.trim()
}

// IF 摘要（多个触发用 且/或 连接）
export function triggersSummary(scene) {
  const list = (scene.triggers || []).map(triggerText).filter(Boolean)
  if (list.length === 0) return scene.sceneType === 'MANUAL' ? '手动执行' : '无触发条件'
  const sep = scene.matchType === 'ANY' ? ' 或 ' : ' 且 '
  return list.join(sep)
}

// THEN 摘要
export function actionsSummary(scene) {
  const list = (scene.actions || []).map(actionText).filter(Boolean)
  return list.length ? list.join('；') : '无动作'
}

function formatValue(v) {
  if (v === true) return '开启'
  if (v === false) return '关闭'
  return v == null ? '' : String(v)
}
