# =====================================================================
# local-env.ps1 — 本机私有配置共享库（非入口脚本）
#
# 注意：本文件含中文注释，必须保存为 UTF-8 with BOM 编码——Windows
#       PowerShell 5.1 会把无 BOM 的 UTF-8 按 ANSI 读取，中文直接
#       破坏语法解析（开发规范 §1）。
#
# 定位：供 run-service.ps1、搭建环境和手工调用 Maven Wrapper 的会话引入。
#       提供 .env 读取、环境变量注入、settings 解析和前置依赖探测函数。
#
# 兼容性：必须在 Windows PowerShell 5.1 与 PowerShell 7 下行为一致，
#       故只使用两者交集语法。原因：mvnw.cmd 内部固定调用 PS 5.1
#       （取 $HOME 算分发包目录），而 run-service.ps1 阶段 2b 的调试窗口固定
#       用 pwsh 7，两条链路共存。
#
# 对照关系（三把钥匙各管一处，不可混用）：
#   MAVEN_USER_HOME   → 只影响 wrapper 分发包落点（mvnw.cmd 读它）
#   MVNW_REPOURL      → 只影响 wrapper 下载 Maven 分发包的源
#   MAVEN_REPO_LOCAL  → 依赖仓库落点，只经 settings.xml 的
#                       <localRepository> 生效（Maven 3.9 不认
#                       MAVEN_USER_HOME，那是 Maven 4 的语义）
# =====================================================================

function Read-LocalEnvFile {
    param([string]$Path)

    # 逐行解析 KEY=VALUE：
    #   - 跳过空行与 # 开头的注释行
    #   - 按「第一个 =」切分（值可能是含 = 的 URL）
    #   - 剥掉值两端成对引号
    #   - File::ReadAllLines 默认 UTF-8 且会检测并剥离 BOM
    $map = @{}
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) { return $map }

    foreach ($raw in [System.IO.File]::ReadAllLines($Path)) {
        $line = ($raw -replace '^\uFEFF', '').Trim()
        if ($line -eq '' -or $line.StartsWith('#')) { continue }

        $idx = $line.IndexOf('=')
        if ($idx -lt 1) { continue }

        $key = $line.Substring(0, $idx).Trim()
        $value = $line.Substring($idx + 1).Trim()

        if ($value.Length -ge 2) {
            $first = $value.Substring(0, 1)
            $last = $value.Substring($value.Length - 1, 1)
            if (($first -eq '"' -and $last -eq '"') -or ($first -eq "'" -and $last -eq "'")) {
                $value = $value.Substring(1, $value.Length - 2)
            }
        }

        if ($key -ne '') { $map[$key] = $value }
    }
    return $map
}

function Add-PathPrefix {
    param([string]$Directory)

    # 把目录前置进 PATH，先判重：避免重复 dot-source / 重复执行造成叠加。
    if ([string]::IsNullOrWhiteSpace($Directory)) { return }
    foreach ($entry in ($env:Path -split ';')) {
        if ($entry.Trim() -eq '') { continue }
        if ($entry.TrimEnd('\') -ieq $Directory.TrimEnd('\')) { return }
    }
    $env:Path = "$Directory;$env:Path"
}

function Import-LocalDevEnv {
    param([string]$Root)

    # 读 $Root\.env 并注入环境变量，返回配置哈希表供调用方判断与使用。
    # .env 缺失时不注入任何变量、也不报错（返回 EnvFileExists=$false），
    # 使未配置设备的入口行为与引入本机制之前保持一致。
    $result = @{
        EnvFileExists  = $false
        JdkHome        = ''
        MavenUserHome  = ''
        MavenRepoLocal = ''
        MavenMirrorUrl = ''
        MavenSettings  = ''
        MavenHome      = ''
        MvnwRepoUrl    = ''
        MysqlHostPort  = ''
        RedisHostPort  = ''
        NacosHttpPort  = ''
        NacosGrpcPort  = ''
        Values         = @{}
    }

    $envFile = Join-Path $Root ".env"
    if (-not (Test-Path -LiteralPath $envFile -PathType Leaf)) { return $result }

    $map = Read-LocalEnvFile -Path $envFile
    $result.Values = $map
    $result.EnvFileExists = $true
    $result.JdkHome = [string]$map["JDK_HOME"]
    $result.MavenUserHome = [string]$map["MAVEN_USER_HOME"]
    $result.MavenRepoLocal = [string]$map["MAVEN_REPO_LOCAL"]
    $result.MavenMirrorUrl = [string]$map["MAVEN_MIRROR_URL"]
    $result.MavenSettings = [string]$map["MAVEN_SETTINGS"]
    $result.MavenHome = [string]$map["MAVEN_HOME"]
    $result.MvnwRepoUrl = [string]$map["MVNW_REPOURL"]
    $result.MysqlHostPort = [string]$map["MYSQL_HOST_PORT"]
    $result.RedisHostPort = [string]$map["REDIS_HOST_PORT"]
    $result.NacosHttpPort = [string]$map["NACOS_HTTP_PORT"]
    $result.NacosGrpcPort = [string]$map["NACOS_GRPC_PORT"]

    # JDK：注入 JAVA_HOME（mvnw.cmd 内部靠它定位 java）并把 bin 前置进 PATH
    # （工具链候选与 IDE 外的手工 mvn 调用都受益）。
    if ($result.JdkHome -ne '') {
        $env:JAVA_HOME = $result.JdkHome
        Add-PathPrefix -Directory (Join-Path $result.JdkHome "bin")
    }
    # Maven 相关：仅在配置了非空值时才注入，留空即保持 Wrapper/Maven 默认行为。
    if ($result.MavenUserHome -ne '') { $env:MAVEN_USER_HOME = $result.MavenUserHome }
    if ($result.MavenHome -ne '') { $env:MAVEN_HOME = $result.MavenHome }
    if ($result.MvnwRepoUrl -ne '') { $env:MVNW_REPOURL = $result.MvnwRepoUrl }

    # 中间件宿主端口：同样是**本机私有事实**——哪几个端口在本机可用取决于
    # WinNAT/Hyper-V 动态保留区间（踩坑 通-17），各设备不同，故允许 .env 覆盖。
    # 留空即不注入，运行时落回 compose / application.yaml 里的默认值。
    # Spring 侧以 ${VAR:默认值} 占位符消费同名环境变量。
    if ($result.MysqlHostPort -ne '') { $env:MYSQL_HOST_PORT = $result.MysqlHostPort }
    if ($result.RedisHostPort -ne '') { $env:REDIS_HOST_PORT = $result.RedisHostPort }
    if ($result.NacosHttpPort -ne '') { $env:NACOS_HTTP_PORT = $result.NacosHttpPort }
    if ($result.NacosGrpcPort -ne '') { $env:NACOS_GRPC_PORT = $result.NacosGrpcPort }

    return $result
}

function Get-MavenSettingsArgs {
    param([hashtable]$LocalEnv, [string]$Root)

    # 解析 settings.xml 路径，返回给 mvnw 的 -s 参数（含引号），无命中返回空串。
    # 优先级（从高到低）：
    #   1) .env 的 MAVEN_SETTINGS（用户显式指定，不探测不生成）
    #   2) MAVEN_USER_HOME\settings.xml（项目推荐的本机配置位置）
    #   3) MAVEN_HOME\conf\settings.xml（沿用踩坑 通-10 的既有修复）
    #   4) %USERPROFILE%\.m2\settings.xml（最后兜底）
    # 路径统一用单引号包裹：路径含空格时，Start-Process / Invoke-Expression
    # 的字符串拼接不会被截断（PS 5.1 经典坑，见 run-service.ps1 既有注释）。
    $candidates = @()
    if ($LocalEnv -and $LocalEnv.MavenSettings -ne '') { $candidates += $LocalEnv.MavenSettings }
    if ($LocalEnv -and $LocalEnv.MavenUserHome -ne '') { $candidates += (Join-Path $LocalEnv.MavenUserHome "settings.xml") }
    if ($env:MAVEN_HOME) { $candidates += (Join-Path $env:MAVEN_HOME "conf\settings.xml") }
    if ($env:USERPROFILE) { $candidates += (Join-Path $env:USERPROFILE ".m2\settings.xml") }

    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path -LiteralPath $candidate -PathType Leaf)) {
            return "-s '$candidate'"
        }
    }
    return ""
}

function Test-Pwsh7 {
    # 返回 pwsh.exe 的绝对路径；未找到或版本不是 7+ 返回 $null。
    # 用途：Windows 下执行本项目 .ps1 脚本的**统一宿主**（见开发规范 §1），以及
    # run-service.ps1 阶段 2b 的调试窗口宿主。缺失/版本不符时必须由
    # 调用方给出安装指引，否则 Start-Process 只会抛笼统的「启动失败」，真因
    # 被埋掉。
    #
    # 「存在」不等于「可用」（本函数的核心判据）：
    #   1. 只验路径存在会命中 0 字节的 App Execution Alias（商店版 PowerShell
    #      未安装时 WindowsApps\pwsh.exe 就是这种占位符，执行后转发到
    #      Windows PowerShell 5.1），属「探测通过、实际拿不到 7」的假阳性。
    #   2. 商店版 PowerShell 安装在 C:\Program Files\WindowsApps\<包名>\，
    #      是受保护目录，传统的 Program Files\PowerShell\7 探测看不见它；
    #      故 Get-Command（走 PATH/别名）是第一优先，目录探测仅作兜底。
    #   3. 版本必须**实际执行回读**，不能靠文件属性推断。
    #
    # 版本复核经实际执行 pwsh -Command 取 $PSVersionTable.PSVersion.Major，
    # 与 Test-JdkVersion 的「回读复核」同源思路（环境就绪判据不能只看存在性）。
    $cmd = Get-Command "pwsh.exe" -ErrorAction SilentlyContinue
    $candidates = @()
    if ($cmd) { $candidates += $cmd.Source }

    # PATH 未刷新时的兜底探测。注意商店版落在 WindowsApps（受保护目录），
    # 传统 Program Files\PowerShell\7 仅覆盖 MSI 安装形态，故两者都列。
    foreach ($path in @("$env:ProgramFiles\PowerShell\7\pwsh.exe", "$env:LOCALAPPDATA\Microsoft\WindowsApps\pwsh.exe")) {
        if ($path -and (Test-Path -LiteralPath $path -PathType Leaf)) { $candidates += $path }
    }
    # 去重（Get-Command 命中的往往就是 WindowsApps 那个）
    $candidates = @($candidates | Select-Object -Unique)

    foreach ($candidate in $candidates) {
        $major = Get-PwshMajorVersion -PwshExe $candidate
        if ($major -ge 7) { return $candidate }
    }
    return $null
}

function Get-PwshMajorVersion {
    param([string]$PwshExe)

    # 实际执行回读 PowerShell 主版本号；不可执行或非数字输出返回 -1。
    # 经 cmd /c 合并 stderr，避免 $ErrorActionPreference='Stop' 下把 stderr
    # 包装成 ErrorRecord 抛 NativeCommandError（PS 5.1 经典坑，与
    # Test-JdkVersion 同因）。-NoProfile/-NonInteractive 保证输出干净。
    if ([string]::IsNullOrWhiteSpace($PwshExe)) { return -1 }

    $output = (cmd /c "`"$PwshExe`" -NoProfile -NonInteractive -Command `"`$PSVersionTable.PSVersion.Major`" 2>&1") | Out-String
    $text = $output.Trim()
    $major = 0
    if ([int]::TryParse($text, [ref]$major)) { return $major }
    return -1
}

function Test-JdkVersion {
    param([string]$JavaExe, [string]$ExpectedVersion)

    # 回读 java 版本并复核主版本号，供调试与初始化共用。
    # java -version 输出走 stderr：在 $ErrorActionPreference='Stop' 下用
    # PowerShell 的 2>&1 会把 stderr 包装成 ErrorRecord 并抛
    # NativeCommandError（PS 5.1 经典坑），故经 cmd /c 合并后取纯文本。
    if ([string]::IsNullOrWhiteSpace($JavaExe)) { return $false }
    if (-not (Test-Path -LiteralPath $JavaExe -PathType Leaf)) { return $false }

    $versionOutput = (cmd /c "`"$JavaExe`" -version 2>&1") | Out-String
    return ($versionOutput -match ('version "?' + [regex]::Escape($ExpectedVersion) + '\b'))
}

function Get-MiddlewareDefaultPorts {
    # 宿主端口**默认值**的权威定义点。docker\docker-compose.yml 的 `${VAR:-默认}`
    # 与两个 application.yaml 的同名占位符默认值必须与本表一致（改默认值须同轮
    # 改这三处；Get-MiddlewarePortConfigIssue 只校验有效端口和 Nacos 端口关系）。
    #
    # 为什么允许 .env 覆盖：端口可用性取决于本机 WinNAT/Hyper-V **动态**保留区间
    # （踩坑 通-17/通-9），每台设备不同——属机器私有事实，不该硬编码进仓库。
    return [ordered]@{
        MYSQL_HOST_PORT = 13306
        REDIS_HOST_PORT = 16379   # 6379 曾被本机保留区间 6290-6389 吞掉（通-17）
        NACOS_HTTP_PORT = 18848
        NACOS_GRPC_PORT = 19848   # 不变式：= NACOS_HTTP_PORT + 1000（nacos-client 规则）
    }
}

function Get-MiddlewareEffectivePorts {
    # 有效端口 = .env 覆盖值（Import-LocalDevEnv 已注入为同名环境变量）或默认值。
    $ports = Get-MiddlewareDefaultPorts
    foreach ($key in @($ports.Keys)) {
        $envValue = [System.Environment]::GetEnvironmentVariable($key)
        if (-not [string]::IsNullOrWhiteSpace($envValue)) { $ports[$key] = $envValue }
    }
    return $ports
}

function Get-MiddlewarePortConfigIssue {
    # 返回空串 = 端口配置自洽；否则返回一句话问题（含处置），供调用方直接报出。
    # 这是**结构判据**：只看配置本身是否自洽，不依赖运行时（无需容器在跑）。
    $ports = Get-MiddlewareEffectivePorts
    $keys = @('MYSQL_HOST_PORT', 'REDIS_HOST_PORT', 'NACOS_HTTP_PORT', 'NACOS_GRPC_PORT')
    $issues = @()
    foreach ($key in $keys) {
        $value = "$($ports[$key])"
        if ($value -notmatch '^\d+$') {
            $issues += "$key=$value 不是合法端口（应为 1-65535 的整数）"
        } elseif ([int]$value -lt 1 -or [int]$value -gt 65535) {
            $issues += "$key=$value 超出端口范围 1-65535"
        }
    }
    if ($issues.Count -eq 0) {
        # nacos-client 以「server-addr 端口 + 1000」连 gRPC，两个端口必须成对；
        # 错配时**端口探测会通过而应用注册失败**（ErrCode:-401，踩坑 通-9），
        # 属"探测绿、实际坏"的假阴性，必须在此拦掉。
        if ([int]$ports['NACOS_GRPC_PORT'] -ne ([int]$ports['NACOS_HTTP_PORT'] + 1000)) {
            $issues += "NACOS_GRPC_PORT($($ports['NACOS_GRPC_PORT'])) 必须等于 NACOS_HTTP_PORT($($ports['NACOS_HTTP_PORT'])) + 1000（nacos-client 规则，踩坑 通-9）"
        }
    }
    if ($issues.Count -gt 0) {
        return ($issues -join '；') + "。请在项目根 .env 修正（或删除对应键以落回默认值）后重跑。"
    }
    return ''
}

function Get-MiddlewareProbePorts {
    # 探测清单（名称 → 有效端口）。gRPC 单列：踩坑 通-9 的形态是"Nacos HTTP 通而
    # gRPC 不通"，此时应用注册会以 ErrCode:-401 失败。
    # 非法值回退默认值：结构问题由 Get-MiddlewarePortConfigIssue 明确报出，
    # 此处不让它把探测过程本身炸掉（否则只剩笼统异常）。
    $ports = Get-MiddlewareEffectivePorts
    $defaults = Get-MiddlewareDefaultPorts
    $toInt = {
        param($raw, $fallback)
        $n = 0
        if ([int]::TryParse("$raw", [ref]$n)) { return $n }
        return [int]$fallback
    }
    return @(
        @{ Name = "MySQL";      Port = (& $toInt $ports['MYSQL_HOST_PORT'] $defaults['MYSQL_HOST_PORT']) },
        @{ Name = "Redis";      Port = (& $toInt $ports['REDIS_HOST_PORT'] $defaults['REDIS_HOST_PORT']) },
        @{ Name = "Nacos HTTP"; Port = (& $toInt $ports['NACOS_HTTP_PORT'] $defaults['NACOS_HTTP_PORT']) },
        @{ Name = "Nacos gRPC"; Port = (& $toInt $ports['NACOS_GRPC_PORT'] $defaults['NACOS_GRPC_PORT']) }
    )
}

function New-MiddlewareComposeEnvContent {
    # 生成 docker\.env（compose 在项目目录自动加载它）——目的是消掉"compose 的
    # ${VAR:-默认} 与项目根 .env 双源"：正常路径下 compose 拿到的是**显式值**，
    # 与判据、与 Spring 三方同源。
    # 行尾必须 LF：这是给 Linux 侧 compose 读的文件。
    $ports = Get-MiddlewareEffectivePorts
    $lines = @(
        '# 从项目根 .env 同步的宿主端口（生成物，勿手工维护、不入库）',
        '# 端口默认值定义处：scripts\local-env.ps1::Get-MiddlewareDefaultPorts',
        '# 覆盖方式：改项目根 .env 的 MYSQL_HOST_PORT / REDIS_HOST_PORT / NACOS_HTTP_PORT / NACOS_GRPC_PORT',
        "MYSQL_HOST_PORT=$($ports['MYSQL_HOST_PORT'])",
        "REDIS_HOST_PORT=$($ports['REDIS_HOST_PORT'])",
        "NACOS_HTTP_PORT=$($ports['NACOS_HTTP_PORT'])",
        "NACOS_GRPC_PORT=$($ports['NACOS_GRPC_PORT'])",
        ''
    )
    return ($lines -join "`n")
}

function Test-TcpPort {
    param([int]$Port, [string]$TargetHost = "127.0.0.1", [int]$TimeoutMs = 1500)

    # 有界探测：连接被拒/超时统一返回 $false（不透出异常，由调用方汇总报道）。
    # 为什么需要它：**容器 healthy ≠ 宿主可达**。WSL2 的 localhost 转发依赖
    # Windows 侧能绑定该端口，而 WinNAT/Hyper-V 动态保留区间会静默吞掉端口
    # （踩坑 通-9），于是"容器健康"与"应用连得上"相互分离——就绪判据不能只看
    # 表面状态（开发环境搭建 §4）。
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $task = $client.ConnectAsync($TargetHost, $Port)
        if (-not $task.Wait($TimeoutMs)) { return $false }
        return $client.Connected
    } catch {
        return $false
    } finally {
        $client.Dispose()
    }
}

function Get-UnreachableMiddleware {
    param([object[]]$ProbePorts)

    # 返回不可达项数组（每项含 Name/Port）；空数组表示全部可达。
    if (-not $ProbePorts) { $ProbePorts = Get-MiddlewareProbePorts }
    return @($ProbePorts | Where-Object { -not (Test-TcpPort -Port $_.Port) })
}

function Get-DockerCommandContext {
    # 定位当前设备可用的 Docker 入口，返回 @{ Label; Exe; PrefixArgs }；都不可用时返回 $null。
    #
    # 两种形态都要认（开发环境搭建 §3.1）：
    #   1) Windows 侧直接有 docker.exe（Docker Desktop / Windows 引擎）；
    #   2) 引擎装在 WSL 发行版内，经 wsl.exe -e docker 转发（本机现状，踩坑 通-19）。
    # 调用方拿不到入口时应"跳过检查"而不是报错：检查的是本机环境事实，
    # 引擎不可达属另一类问题，由可达性探测负责报。
    # Get-Command 对同名多入口（如 system32\wsl.exe 与 WindowsApps 别名）会返回
    # 多个对象，取第一个，否则 $wsl.Source 是数组、& 调用会拼成一个非法路径。
    $docker = @(Get-Command docker -CommandType Application -ErrorAction SilentlyContinue) | Select-Object -First 1
    if ($docker) {
        return @{ Label = 'docker'; Exe = $docker.Source; PrefixArgs = @() }
    }

    $wsl = @(Get-Command wsl.exe -CommandType Application -ErrorAction SilentlyContinue) | Select-Object -First 1
    if (-not $wsl) { return $null }

    # 这次探测顺带唤醒发行版（踩坑 通-19：唤醒即拉起 dockerd，属预期行为）。
    # 参数逐个传入、不经 cmd /c、模板内不含双引号（踩坑 通-18）。
    $null = & $wsl.Source -e docker version --format '{{.Server.Version}}' 2>$null
    if ($LASTEXITCODE -eq 0) {
        return @{ Label = 'wsl docker'; Exe = $wsl.Source; PrefixArgs = @('-e', 'docker') }
    }
    return $null
}

function ConvertTo-HostPathFromMountSource {
    param([string]$Source)

    # 把容器 bind 源（容器视角的 Linux 路径）还原成宿主可校验的 Windows 路径：
    #   /mnt/d/dev/x  → D:\dev\x   （引擎装在 WSL 内时 docker inspect 的形态）
    #   D:\dev\x      → 原样        （Docker Desktop 直接透传 Windows 路径）
    # 其他形态（如 Docker Desktop 的 /run/desktop/mnt/host/...）无法可靠映射，
    # 返回空串表示"放弃这项校验"——宁可漏报，也不制造误报噪音。
    if ([string]::IsNullOrWhiteSpace($Source)) { return '' }
    if ($Source -match '^[a-zA-Z]:[\\/]') { return $Source }
    if ($Source -match '^/mnt/([a-zA-Z])(/.*)?$') {
        $rest = ''
        if ($Matches[2]) { $rest = $Matches[2] -replace '/', '\' }
        return ($Matches[1].ToUpper() + ':' + $rest)
    }
    return ''
}

function ConvertTo-ComparablePath {
    param([string]$Path)

    # 归一化成可比较的形态：统一正斜杠、/mnt/d 与 d: 对齐、小写、去尾部斜杠。
    # 目的是让"容器 label 里的 Linux 路径"能与"Windows 侧项目路径"直接比。
    if ([string]::IsNullOrWhiteSpace($Path)) { return '' }
    $p = $Path -replace '\\', '/'
    if ($p -match '^/mnt/([a-zA-Z])(/.*)?$') {
        $p = $Matches[1] + ':' + $Matches[2]
    }
    return $p.TrimEnd('/').ToLowerInvariant()
}

function Get-MiddlewareContainerDrift {
    param([string]$Root)

    # 返回"中间件容器配置漂移"问题数组（每项含 Name / Detail / Repair）；空数组 = 无漂移。
    #
    # 为什么需要它：bind 挂载的宿主**绝对**路径在容器创建时固化进 HostConfig，
    # 之后改 compose 或移动整个仓库都不会回写旧容器（踩坑 通-7）。缺席时会以
    # 三种形态发作，本函数逐一拦截：
    #   a) 仓库搬家 → bind 源失效 → 容器起不来，`.State.Error` 记 mount 失败；
    #   b) 源路径被 dockerd 自动建成空目录 → 目录挂到文件（ENOTDIR）/ 文件挂到目录；
    #   c) 容器仍在 running，但挂的是**另一个仓库副本**的目录——表面正常，
    #      实际读的 schema/配置与当前代码脱节，隐蔽性最高。
    # 判据只用容器自身事实（status/Error/labels/mounts），不解析 compose：
    # 解析结果会随 CLI 版本与 cwd 变化，容易制造误报；`config-hash` 同理，故不采用。
    # 无 bind 的容器（redis/nacos 全用具名卷）不参与判定——旧 label 无害，不制造噪音。
    if ([string]::IsNullOrWhiteSpace($Root)) { return @() }

    $docker = Get-DockerCommandContext
    if (-not $docker) { return @() }

    try {
        $psArgs = @($docker.PrefixArgs) + @('ps', '-a', '--filter', 'name=amao-', '--format', '{{.Names}}')
        $names = @(& $docker.Exe @psArgs 2>$null)
        if ($LASTEXITCODE -ne 0) { return @() }
        $names = @($names | Where-Object { $_ -and "$_".Trim() -ne '' })
        if ($names.Count -eq 0) { return @() }

        # 单行模板、字段用 | 分隔。模板内不能出现双引号（踩坑 通-18：经
        # Windows → wsl.exe 两层解析会被剥），故 labels/mounts 整体取 JSON 再解析。
        $template = '{{.Name}}|{{.State.Status}}|{{.State.Error}}|{{json .Mounts}}|{{json .Config.Labels}}'
        $inspectArgs = @($docker.PrefixArgs) + @('inspect', '--format', $template) + $names
        $lines = @(& $docker.Exe @inspectArgs 2>$null)
        if ($LASTEXITCODE -ne 0) { return @() }
    } catch {
        # 检查属"加分项"，任何探测异常都不应把启动流程本身炸掉。
        return @()
    }

    $expectedCompose = ConvertTo-ComparablePath (Join-Path (Join-Path $Root 'docker') 'docker-compose.yml')
    $expectedDir = ConvertTo-ComparablePath (Join-Path $Root 'docker')
    $repair = "在仓库 docker 目录执行 docker compose --env-file .env up -d 让 Compose 重建容器（禁用 start/restart，踩坑 通-7）"

    $issues = @()
    foreach ($line in $lines) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }

        # 从后往前切：最后两段是 JSON，其内部不会出现 |（除非路径含 |，忽略）。
        $parts = $line -split '\|'
        if ($parts.Count -lt 5) { continue }
        $labelsPart = $parts[$parts.Count - 1]
        $mountsPart = $parts[$parts.Count - 2]
        $errorText = ($parts[2..($parts.Count - 3)]) -join '|'

        $container = $parts[0] -replace '^/', ''
        $status = $parts[1]

        $mounts = @()
        if ($mountsPart -and $mountsPart -ne 'null' -and $mountsPart -ne '[]') {
            $mounts = @($mountsPart | ConvertFrom-Json)
        }
        $binds = @($mounts | Where-Object { $_.Type -eq 'bind' })

        $composeFiles = @()
        if ($labelsPart -and $labelsPart -ne 'null' -and $labelsPart -ne '{}') {
            $labels = $labelsPart | ConvertFrom-Json
            $prop = $labels.PSObject.Properties['com.docker.compose.project.config_files']
            if ($prop -and "$($prop.Value)".Trim() -ne '') {
                $composeFiles = @("$($prop.Value)" -split ',' | ForEach-Object { $_.Trim() } | Where-Object { $_ })
            }
        }

        # 判据 1：起不来且带原始错误——这是 a)/b) 的直接形态，报原文最省排查成本。
        if ($status -ne 'running' -and -not [string]::IsNullOrWhiteSpace($errorText)) {
            $short = $errorText.Trim()
            if ($short.Length -gt 240) { $short = $short.Substring(0, 240) + '…' }
            $issues += @{ Name = $container; Detail = "状态 $status，启动错误：$short"; Repair = $repair }
            continue
        }

        if ($binds.Count -eq 0) { continue }

        # 判据 2：有 bind 但创建来源不是当前仓库——c) 的形态。
        if ($composeFiles.Count -gt 0) {
            $matched = $false
            foreach ($f in $composeFiles) {
                $norm = ConvertTo-ComparablePath $f
                if ($norm -eq $expectedCompose) { $matched = $true; break }
                if ($expectedDir -ne '' -and $norm.StartsWith($expectedDir + '/')) { $matched = $true; break }
            }
            if (-not $matched) {
                $issues += @{ Name = $container; Detail = "bind 挂载来自另一个仓库副本（compose 文件：$(($composeFiles) -join '、')）"; Repair = $repair }
                continue
            }
        }

        # 判据 3：bind 源在宿主侧已消失——下次 start 必失败（且 dockerd 可能已把它建成空目录）。
        foreach ($b in $binds) {
            $hostPath = ConvertTo-HostPathFromMountSource "$($b.Source)"
            if ($hostPath -eq '') { continue }
            if (-not (Test-Path -LiteralPath $hostPath)) {
                $issues += @{ Name = $container; Detail = "bind 源在宿主侧已不存在：$($b.Source)（对应 $hostPath）"; Repair = $repair }
            }
        }
    }
    return $issues
}
