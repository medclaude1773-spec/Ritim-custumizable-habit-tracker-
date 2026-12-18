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
run('CAL.push([d,"Proje","10:00–12:00",120,"",false]);go(4)')
assert.ok(run('study().includes("2 sa")'))
console.log('OK')
run('d="2030-01-15";go(4);$("workName").value="Sunum";$("workMin").value="90";addWork()')
assert.ok(run('study().includes("Sunum")&&study().includes("1 sa 30 dk")'))
assert.ok(run('tasks(d).some(x=>x.g===0&&x.m===90)'))
assert.equal(run('taskGroup("Spor",90)'),2)
assert.equal(run('tabsN[3]'),"Fiziksel gelişim")
run('CAL.push([today,"Seminer","09:00–11:00",120,"",true],[add(today,3),"Final","14:00–16:00",120,"",true])')
assert.ok(run('study().includes("3 gün")&&study().includes("Seminer")&&!study().includes("7 sa")'))
