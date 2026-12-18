const $ = selector => document.querySelector(selector)
const element = (tag, text) => {
  const node = document.createElement(tag)
  node.textContent = text
  return node
}
let state, lab, choice, busy = false
async function api(url, init) {
  const response = await fetch('/api/labs' + url, init)
  if (!response.ok) throw Error('HTTP ' + response.status)
  return response.json()
}
function renderProgress() {
  const total = state.lessons.length
  $('#score').textContent = state.completed.length + ' / ' + total
  $('#progress').max = total
  $('#progress').value = state.completed.length
  $('nav').replaceChildren(...state.lessons.map((item, index) => {
    const button = element('button', item.title)
    button.prepend(element('small', state.completed.includes(item.id) ? '✓' : String(index+1).padStart(2,'0')))
    button.setAttribute('aria-current', item.id === lab.id)
    button.onclick = () => select(item)
    return button
  }))
  $('#status').textContent = state.completed.includes(lab.id) ? '✓ Пройдено' : 'Практика'
  $('#export').hidden = !state.events.some(e => e.id === lab.id && !e.passed)
  $('#export').href = '/api/labs/' + lab.id + '/finding'
  $('#events').replaceChildren(...state.events.map(e => element('p',
    new Date(e.time).toLocaleTimeString('ru') + ' · ' + state.lessons.find(l => l.id === e.id).title +
    ' · ' + (e.choice + 1) + (e.passed ? ' · Пройдено' : ' · Повторить'))))
  if (!state.events.length) $('#events').textContent = 'Здесь появятся последние 30 попыток за сессию.'
}
function select(item) {
  if (busy) return
  lab = item
  choice = undefined
  $('#run').disabled = true
  $('#next').hidden = state.lessons.length < 2
  $('#result').replaceChildren()
  $('#category').textContent = item.category
  $('h1').textContent = item.title
  $('#task').textContent = item.task
  $('#evidence').textContent = item.evidence
  $('#options').replaceChildren(...item.options.map((option, i) => {
    const row = element('label','')
    const radio = document.createElement('input')
    radio.type = 'radio'
    radio.name = 'policy'
    radio.onchange = () => {
      choice = i
      $('#run').disabled = false
      $('#result').replaceChildren()
    }
    row.append(radio, element('code', option.code))
    return row
  }))
  renderProgress()
}
function showError(e) {
  $('#error').textContent = 'Не удалось получить ответ стенда. Обновите страницу. ' + e.message
}
$('#next').onclick = () => select(state.lessons[(state.lessons.indexOf(lab)+1) % state.lessons.length])
$('#run').onclick = async () => {
  if (busy || choice === undefined) return
  busy = true
  $('#error').textContent = ''
  document.querySelectorAll('input,button').forEach(el => el.disabled = true)
  try {
    const result = await api('/' + lab.id + '/run', {
      method:'POST', headers:{'Content-Type':'application/json','X-RedLab':'run'},
      body:JSON.stringify({choice})
    })
    state = await api('')
    lab = state.lessons.find(l => l.id === lab.id)
    renderProgress()
    const out = $('#result')
    const passed = result.checks.filter(c => c.passed).length
    out.replaceChildren(element('h2', 'Проверки · ' + passed + ' из ' + result.checks.length))
    for (const c of result.checks) {
      const row = element('div', (c.passed ? '✓  ' : '×  ') + c.name)
      row.className = c.passed ? 'pass' : 'fail'
      row.append(element('b', c.observed + (c.passed ? '' : ' · ожидалось ' + c.expected)))
      out.append(row)
    }
    out.append(element('p', result.feedback))
    out.scrollIntoView({block:'nearest'})
  } catch(e) { showError(e) }
  finally {
    busy = false
    document.querySelectorAll('input,button').forEach(el => el.disabled = false)
  }
}
api('').then(data => {
  state = data
  select(data.lessons.find(l => !data.completed.includes(l.id)) || data.lessons[0])
}).catch(showError)
