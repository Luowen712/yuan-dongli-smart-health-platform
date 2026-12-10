
$ErrorActionPreference = "Stop"
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$doc = $word.Documents.Open("C:\Users\l\Desktop\项目中期检查报告_技术部分_1.3-1.4.docx", $false, $true)
try {
  $pages = $doc.ComputeStatistics(2)
  "PAGES=$pages"
  $n = $doc.Paragraphs.Count
  "PARAS=$n"
  for ($i = 1; $i -le $n; $i++) {
    $p = $doc.Paragraphs.Item($i)
    $r = $p.Range
    $pg = $r.Information(3)
    $txt = $r.Text -replace "[\r\n\a]", ""
    if ($txt.Trim().Length -gt 0) {
      $st = $r.ParagraphFormat.Alignment
      "{0}|{1}|{2}|{3}" -f $i, $pg, $st, $txt.Substring(0, [Math]::Min(24, $txt.Length))
    }
  }
} finally {
  $doc.Close($false)
  $word.Quit()
}
