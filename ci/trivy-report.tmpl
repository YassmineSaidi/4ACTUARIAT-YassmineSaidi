<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>GestionProjets - Trivy Security Report</title>
<style>
body {font-family:Arial;background:#f1f5f9;padding:40px;color:#1e293b;}
.container {max-width:1000px;margin:auto;}
header {background:#14243a;color:white;padding:25px;border-radius:12px;}
.cards {display:flex;gap:20px;margin:25px 0;}
.card {background:white;padding:25px;border-radius:12px;flex:1;}
.number {font-size:38px;font-weight:bold;}
.green {color:#15803d;}
.red {color:#dc2626;}
table {width:100%;border-collapse:collapse;background:white;}
th,td {padding:15px;border-bottom:1px solid #ddd;text-align:left;}
th {background:#14243a;color:white;}
</style>
</head>
<body>
<div class="container">

<header>
<h1>GestionProjets - Trivy Security Report</h1>
<p>DevSecOps | Yassmine Saidi | 4ACTUARIAT</p>
</header>

{{ $high := 0 }}
{{ $critical := 0 }}
{{ range . }}
  {{ range .Vulnerabilities }}
    {{ if eq .Severity "HIGH" }}
      {{ $high = add $high 1 }}
    {{ end }}
    {{ if eq .Severity "CRITICAL" }}
      {{ $critical = add $critical 1 }}
    {{ end }}
  {{ end }}
{{ end }}

<div class="cards">
<div class="card">
<h3>HIGH</h3>
<div class="number">{{ $high }}</div>
</div>

<div class="card">
<h3>CRITICAL</h3>
<div class="number">{{ $critical }}</div>
</div>

<div class="card">
<h3>Security Gate</h3>
{{ if and (eq $high 0) (eq $critical 0) }}
<div class="number green">PASSED</div>
{{ else }}
<div class="number red">FAILED</div>
{{ end }}
</div>
</div>

{{ range . }}
<div class="card">
<h2>{{ html .Target }}</h2>

{{ if .Vulnerabilities }}
<table>
<tr>
<th>CVE</th>
<th>Package</th>
<th>Severity</th>
<th>Installed</th>
<th>Fixed</th>
</tr>

{{ range .Vulnerabilities }}
<tr>
<td>{{ html .VulnerabilityID }}</td>
<td>{{ html .PkgName }}</td>
<td>{{ html .Severity }}</td>
<td>{{ html .InstalledVersion }}</td>
<td>{{ html .FixedVersion }}</td>
</tr>
{{ end }}

</table>
{{ else }}
<p class="green">Aucune vulnérabilité HIGH ou CRITICAL détectée.</p>
{{ end }}

</div>
{{ end }}

<p>ESPRIT | GestionProjets | CI/CD Security</p>
</div>
</body>
</html>
