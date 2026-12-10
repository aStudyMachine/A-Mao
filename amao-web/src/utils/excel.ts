const XLSX_MIME = 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'

/** Excel 接入点：首版无页面，调用方按需动态 import 本模块后再使用。 */
export async function exportRows(rows: Record<string, unknown>[], fileName: string): Promise<void> {
  const { Workbook } = await import('exceljs')
  const workbook = new Workbook()
  const sheet = workbook.addWorksheet('数据')
  const keys = Object.keys(rows[0] ?? {})
  sheet.columns = keys.map((key) => ({ header: key, key }))
  sheet.addRows(rows)

  const buffer = await workbook.xlsx.writeBuffer()
  const url = URL.createObjectURL(new Blob([buffer], { type: XLSX_MIME }))
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  link.click()
  URL.revokeObjectURL(url)
}
