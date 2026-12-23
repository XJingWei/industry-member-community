# 行业会员社区 · 商会、协会与校友会的名录和供需对接

制造业商会找打样供应商，文旅协会对接研学课程，校友会发布实习需求。切换组织后可以查会员专长、发布供需、查看可对接成员，并在合作结束后关闭信息。

**操作流程**　选组织 → 查名录 → 发布供需 → 查看同类资源 → 关闭已解决的信息

[本地运行](#本地运行) · [实现细节](docs/design.md) · [GitHub](https://github.com/XJingWei/industry-member-community) · [Gitee](https://gitee.com/hjw_Blog/industry-member-community) · [English](README.en.md)

## 友猫社区体验与交流

[产品官网](https://www.chongyou.info/) · [手机 H5](https://m.youmao.pro/) · [App 下载](https://app.youmao.pro/) · [Web 入口](https://www.youmao.pro/) · [功能文档](https://www.yuque.com/ecvnlg/bi6m7t)

<table>
  <thead>
    <tr>
      <th>App 体验（Android / iOS）</th>
      <th>手机 H5 体验</th>
      <th>微信小程序体验</th>
      <th>微信交流</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="https://app.youmao.pro/"><img src="./docs/product/app-qr.png" alt="友猫 App 下载与体验二维码" width="126"></a></td>
      <td align="center"><a href="https://m.youmao.pro/"><img src="./docs/product/h5-qr.png" alt="友猫 H5 体验二维码" width="126"></a></td>
      <td align="center"><img src="./docs/product/mini-qr.jpg" alt="友猫微信小程序体验码" width="126"></td>
      <td align="center"><img src="./docs/product/wechat.png" alt="友猫微信联系二维码" width="144"></td>
    </tr>
  </tbody>
</table>

从友猫圈子查看成员发布的主题和动态，打开用户主页，再进入消息页体验沟通流程。下方本地示例单独演示行业名录和供需匹配。 H5 如提示登录，请按页面指引操作。

友猫完整产品采用 uni-app 前端和 Java Spring Boot 微服务架构。上方入口及产品图用于体验完整社区。本仓库是独立的单服务示例，使用虚构数据，不连接线上业务系统。

![友猫社区真实首页与内容发现入口](./docs/product/youmao-preview.webp)

## 本地运行

需要 JDK 17、Maven 和 Node.js 22 或更高版本。先在项目根目录启动 Spring Boot 服务。

```bash
git clone https://github.com/XJingWei/industry-member-community.git
cd industry-member-community
mvn spring-boot:run
```

另开一个终端，进入同一项目目录启动 uni-app 前端。

```bash
npm ci
npm run dev:h5
```

打开 [本地 H5](http://127.0.0.1:4189/)。服务端监听 `127.0.0.1:8099`，H2 数据保存在 `data/`。

## 操作验证

1. 在「制造业商会」搜索“金属加工”，查看余江的专长。搜索只过滤名录，供需大厅保持完整。
2. 以林禾的演示身份点「发布供需」，选择「我需要」和「打样」，填写“需要少量铝件打样”。发布后能看到余江的对应资源。
3. 点「关闭信息」，这条需求会保留为已关闭，其他资源不再匹配它。
4. 切换到「文旅协会」选择研学，或在「校友会」选择实习。三个组织使用各自的名录与分类。

## 接口与实现

| 接口 | 用途 |
| --- | --- |
| GET /api/{org}/board | 查询当前组织的会员、分类及供需匹配结果，q 可搜索姓名和专长 |
| POST /api/{org}/listings | 校验组织成员与分类，发布 need 或 offer |
| POST /api/{org}/listings/{id}/close | 仅允许当前组织内的原发布人关闭未结束的信息 |

**[同一套会员名录如何适配商会、行业协会和校友会？](docs/design.md)**

[uni-app 页面](src/pages/index.vue) · [Java 接口](src/main/java/dev/samples/network/MemberApi.java) · [数据表](src/main/resources/schema.sql) · [自动化测试](src/test/java/dev/samples/network/MemberApiTest.java)

组织与成员均为虚构。示例通过明确的分类规则匹配供需，没有接入真实会员认证、联系方式交换或自动撮合。

## 测试与构建

```bash
mvn verify
npm run build:h5
npm run build:mp-weixin
```

H5 产物位于 `dist/build/h5`。将 `dist/build/mp-weixin` 导入微信开发者工具并配置自己的 AppID。真机联调需要在构建前设置 `VITE_API` 为自己的 HTTPS 地址（包含 `/api`），并配置合法域名。当前为本机开发示例，正式部署前需要接入登录、服务端权限校验与跨域配置。

示例源码采用 [MIT 许可](LICENSE)。产品图、名称和二维码保留相关权利。

## 友猫 V2 完整产品界面

两张长图直接展示首页、动态广场、圈子、个人中心、即时通讯与运营模块。

![友猫社区 V2 产品界面长图一，包括首页、动态广场、话题与圈子](./docs/product/youmao-v2-1.webp)

![友猫社区 V2 产品界面长图二，包括个人中心、消息、即时通讯和运营模块](./docs/product/youmao-v2-2.webp)
