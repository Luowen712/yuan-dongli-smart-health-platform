
$ErrorActionPreference = "Stop"
$word = New-Object -ComObject Word.Application
$word.Visible = $false
foreach ($f in @("C:\Users\l\Desktop\项目中期检查报告_技术部分_1.3-1.4.docx", "C:\Users\l\Desktop\项目中期检查报告_技术部分.docx")) {
  $d = $word.Documents.Open($f, $false, $true)
  try {
    "FILE=" + $f
    "PAGES=" + $d.ComputeStatistics(2)
    "PARAS=" + $d.Paragraphs.Count
    "SECTIONS=" + $d.Sections.Count
    "TABLES=" + $d.Tables.Count
    "INLINE=" + $d.InlineShapes.Count
    "STORY=" + $d.StoryRanges.Count
    $t = $d.Content.Text
    "LEN=" + $t.Length
    "HEAD=" + $t.Substring(0, [Math]::Min(120, $t.Length)).Replace("`r", "|")
    $found = $t.Contains("项目前期通过问卷调查")
    "HAS_11=" + $found
    $found2 = $t.Contains("1.3 初步完成")
    "HAS_13=" + $found2
  } finally { $d.Close($false) }
}
$word.Quit()
