import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import vm from 'node:vm'
const html=readFileSync('src/main/assets/index.html','utf8')
const elements={},data=new Map()
const ctx=vm.createContext({
  window:{addEventListener(){},scrollTo(){}},
  document:{getElementById:id=>elements[id]??={},querySelector:()=>({}),querySelectorAll:()=>[],addEventListener(){}},
  localStorage:{getItem:k=>data.get(k),setItem:(k,v)=>data.set(k,v)},
  location:{},navigator:{},setInterval(){},setTimeout(){},confirm:()=>true
})
const run=code=>vm.runInContext(code,ctx)
run(html.split('<script>')[1].split('</script>')[0])
assert.equal(run('CAL.length'),0)
for(let tab=0;tab<6;tab++)assert.ok(run('go('+tab+');$("view").innerHTML.length>100'))
run('go(2);toggle(T.findIndex(x=>x.g===4))')
assert.ok(run('habitRing().includes("1 / 2")'))
run('CAL.push([d,"TYT Test","10:00–12:00",120,"",false]);go(4)')
assert.ok(run('study().includes("2 sa")'))
console.log('OK')
