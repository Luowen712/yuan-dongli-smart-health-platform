
$ErrorActionPreference = "Stop"
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$d = $word.Documents.Open("C:\Users\l\Desktop\元动力智能健康平台\_rev_copy.docx", $false, $false)
try {
  "PAGES=" + $d.ComputeStatistics(2)
  "PARAS=" + $d.Paragraphs.Count
  "P1=" + $d.Paragraphs.Item(1).Range.Text.Trim()
  "P2=" + $d.Paragraphs.Item(2).Range.Text.Trim().Substring(0,30)
  "BOLD_P2=" + $d.Paragraphs.Item(2).Range.Font.Bold
  "LAST=" + $d.Paragraphs.Item($d.Paragraphs.Count).Range.Text.Trim().Substring(0,20)
  $d.SaveAs2("C:\Users\l\Desktop\元动力智能健康平台\_rev_copy.txt", 2)
} finally { $d.Close($false) }
$word.Quit()
