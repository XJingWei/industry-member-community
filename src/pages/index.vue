<template>
  <view class="page">
    <view class="band">
      <text class="eyebrow">MEMBER DIRECTORY</text>
      <text class="head">{{ groups[org] }}</text>
      <text class="text">查看会员专长，发布资源或寻找合作。</text>
    </view>
    <view class="row">
      <button v-for="code in codes" :key="code" :disabled="busy" :class="['btn',{on:org===code}]" @click="select(code)">{{ groups[code] }}</button>
    </view>
    <text v-if="error" class="warn" @click="load">{{ error }} · 点击刷新</text>
    <view class="row">
      <input class="field grow" v-model="q" placeholder="按姓名或专长查会员" @confirm="load" />
      <button class="btn" :disabled="busy" @click="load">查名录</button>
    </view>
    <view v-if="result">
      <view class="card">
        <text class="title">会员名录</text>
        <text class="hint" v-if="!result.directory.length">没有匹配的会员。</text>
        <view class="spread" v-for="m in result.directory" :key="m.id">
          <text class="tag">{{ m.name }}</text>
          <text class="text">{{ m.expertise }}</text>
        </view>
      </view>
      <view class="spread">
        <text class="title">供需大厅</text>
        <button class="btn on" @click="editing=!editing">{{ editing?'收起':'发布供需' }}</button>
      </view>
      <view v-if="editing" class="card">
        <text class="hint">演示会员 · 林禾</text>
        <view class="row">
          <button v-for="key in kinds" :key="key" :class="['btn',{on:key===kind}]" @click="kind=key">{{ labels[key] }}</button>
        </view>
        <view class="row">
          <button v-for="s in result.topics" :key="s" :class="['btn',{on:s===topic}]" @click="topic=s">{{ s }}</button>
        </view>
        <textarea class="field area" v-model="body" maxlength="160" placeholder="说明资源或需求，勿填写真实联系方式" />
        <view class="row">
          <button class="btn on" :disabled="busy || !body.trim() || !topic" @click="publish">提交发布</button>
        </view>
      </view>
      <view v-for="r in result.listings" :key="r.item.id" class="card">
        <view class="spread">
          <text class="tag">{{ labels[r.item.kind] }} · {{ r.item.topic }}</text>
          <text class="hint">{{ names[r.item.member] }}</text>
        </view>
        <text class="text">{{ r.item.body }}</text>
        <text v-if="r.item.closed" class="hint">已关闭</text>
        <view v-else>
          <text class="hint">可对接资源 · {{ r.matches.length }}</text>
          <view v-for="m in r.matches" :key="m.id" class="match">{{ names[m.member] }} · {{ m.body }}</view>
          <button v-if="r.item.member==='lin'" class="btn" :disabled="busy" @click="close(r.item.id)">关闭信息</button>
        </view>
      </view>
    </view>
  </view>
</template>
<script setup>
import {ref,onMounted} from 'vue'
import {useScreen} from '../api.js'
const groups = {factory:'制造业商会',tour:'文旅协会',alumni:'校友会'}
const names = {lin:'林禾',yu:'余江',shan:'山野'}
const codes = Object.keys(groups)
const labels = {need:'我需要',offer:'我提供'}
const kinds = Object.keys(labels)
const org = ref('factory')
const q = ref('')
const topic = ref('')
const body = ref('')
const editing = ref(false)
const kind = ref('need')
const {result,error,busy,load,post} = useScreen(() => ['/'+org.value+'/board',{q:q.value}])
function select(code) {
  org.value=code
  editing.value=false
  q.value=topic.value=body.value=''
  kind.value='need'
  load()
}
function publish() {
  post('/'+org.value+'/listings',{member:'lin',topic:topic.value,kind:kind.value,body:body.value},()=>{
    body.value=''
    editing.value=false
  })
}
function close(id) {
  post('/'+org.value+'/listings/'+id+'/close?member=lin',{})
}
onMounted(load)
</script>
<style>
.match { background:#edf4fa; color:#143b5c; padding:12px; margin:8px 0; border-radius:12px; overflow-wrap:anywhere; }
</style>
