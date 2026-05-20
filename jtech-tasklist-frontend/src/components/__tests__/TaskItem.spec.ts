import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import TaskItem from '../TaskItem.vue'

const vuetify = createVuetify({ components, directives })

function factory(task = { id: '1', title: 'Estudar', completed: false, tasklistId: 'L1' }) {
  return mount(TaskItem, {
    props: { task },
    global: { plugins: [vuetify] },
    attachTo: document.body,
  })
}

describe('TaskItem', () => {
  it('renders the task title', () => {
    const wrapper = factory()
    expect(wrapper.text()).toContain('Estudar')
  })

  it('emits toggle when checkbox is changed', async () => {
    const wrapper = factory()
    await wrapper.findComponent({ name: 'VCheckboxBtn' }).vm.$emit('update:modelValue', true)
    expect(wrapper.emitted('toggle')).toBeTruthy()
  })

  it('emits remove and edit when action buttons clicked', async () => {
    const wrapper = factory()
    const buttons = wrapper.findAllComponents({ name: 'VBtn' })
    await buttons[0].trigger('click')
    await buttons[1].trigger('click')
    expect(wrapper.emitted('edit')).toBeTruthy()
    expect(wrapper.emitted('remove')).toBeTruthy()
  })
})
