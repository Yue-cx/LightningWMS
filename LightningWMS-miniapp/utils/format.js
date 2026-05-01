export function money(value) {
  const number = Number(value || 0)
  return number.toFixed(2)
}

export function qty(value) {
  const number = Number(value || 0)
  if (Number.isInteger(number)) {
    return String(number)
  }
  return number.toFixed(3).replace(/0+$/, '').replace(/\.$/, '')
}

export function safeText(value, fallback) {
  if (value === null || typeof value === 'undefined' || value === '') {
    return fallback || '-'
  }
  return value
}

export function shortDateTime(value) {
  if (!value) {
    return '-'
  }
  return String(value).replace('T', ' ').slice(0, 16)
}

export function productSpecText(item) {
  const spec = item && item.spec ? String(item.spec) : ''
  const unit = item && item.unit ? String(item.unit) : ''
  if (!spec && !unit) {
    return '常规规格'
  }
  if (!unit || spec.indexOf(unit) !== -1) {
    return spec || unit
  }
  return spec ? spec + ' / ' + unit : unit
}

export function productMetaText(item) {
  const categoryName = item && item.categoryName ? item.categoryName : '未分类'
  return categoryName + ' · ' + productSpecText(item)
}
