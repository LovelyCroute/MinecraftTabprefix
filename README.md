# TabPrefix

一个 Minecraft 服务器插件，用于管理玩家在 Tab 列表中显示的名称前缀和头衔。

## 功能特性

- ✅ Tab 列表前缀管理
- ✅ 玩家自定义头衔系统
- ✅ 铁砧 GUI 界面修改头衔
- ✅ 经济系统集成（需要 MoneyPlugin）
- ✅ 权限组前缀支持
- ✅ 颜色代码支持
- ✅ 按头衔字数智能排序
- ✅ 头衔默认绿色显示

## 环境要求

- Minecraft 版本：1.21.4
- 服务端：Purpur（或兼容的服务端）
- Java 版本：21
- 依赖插件：MoneyPlugin（可选，用于经济功能）

## 安装方法

1. 下载最新版本的 `TabPrefix-1.0.0.jar`
2. 将 jar 文件放入服务器的 `plugins` 文件夹
3. 重启服务器或使用 `/reload` 命令
4. 配置 `plugins/TabPrefix/config.yml`

## 命令

### 玩家命令

- `/title` 或 `/头衔` - 打开铁砧 GUI 界面修改自己的头衔
  - 需要权限：`tabprefix.use`（默认所有玩家）
  - 费用：2000 硬币（可配置）
  - 支持颜色代码：`&c红色 &a绿色 &b蓝色` 等

### 管理员命令

- `/tabprefix set <玩家> <前缀>` - 为指定玩家设置前缀
- `/tabprefix remove <玩家>` - 移除指定玩家的前缀
- `/tabprefix reload` - 重载配置文件
- 别名：`/prefix`
- 需要权限：`tabprefix.admin`（默认 OP）

## 配置文件

```yaml
# TabPrefix 配置文件

# 玩家修改头衔的费用
title-cost: 2000

# 默认前缀 (留空则无默认前缀)
default-prefix: ""

# 前缀组配置
groups:
  vip:
    permission: "tabprefix.group.vip"
    prefix: "&6[VIP] "

# 玩家个人前缀 (由命令设置，自动保存)
players: {}
```

## 权限节点

- `tabprefix.admin` - 管理员权限（默认：OP）
- `tabprefix.use` - 使用头衔功能（默认：所有玩家）
- `tabprefix.group.<组名>` - 权限组前缀

## 特性说明

### 头衔排序

插件会根据头衔字数自动排序 Tab 列表：
- 头衔短的玩家排在前面
- 头衔长的玩家排在中间
- 没有头衔的玩家排在最后
- 形成类似表格的分栏效果

### 颜色支持

支持 Minecraft 颜色代码：
- `&0-&9` - 数字颜色
- `&a-&f` - 字母颜色
- `&k-&r` - 格式代码（混淆、粗体、删除线等）
- 默认颜色：绿色（`&a`）

### 经济系统

- 修改头衔需要花费硬币（默认 2000）
- 管理员修改免费
- 需要安装 MoneyPlugin 插件

## 构建

```bash
mvn clean package
```

构建后的 jar 文件位于 `target/TabPrefix-1.0.0.jar`

## 开发者

- 作者：TouchStudio
- 版本：1.0.0

## 许可证

本项目采用开源许可证，欢迎贡献代码和提出建议。

## 问题反馈

如有问题或建议，请在 GitHub Issues 中提出。
