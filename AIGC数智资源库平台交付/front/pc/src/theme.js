import { theme } from 'ant-design-vue'

const colorBorder = '#E2E8F0'

export default {
  algorithm: theme.defaultAlgorithm,

  // 全局设置
  token: {
    colorPrimary: '#4F46E5',
    colorWarning: "#D97706",
    colorSuccess: "#18b351",
    colorError: '#E11D48',
    // colorInfo: '#1677ff',

    colorTextBase: '#0F172A',
    colorText: '#475569',
    colorTextHeading: '#1E293B',
    
    colorBackground: '#F8FAFC',
    colorBorder,
    colorBorderSecondary: '#F1F5F9',

    blue: '#4338CA',
    lime: '#84CC16',
    cyan: '#06B6D4',
    purple: '#9333EA',
    pink: '#DB2777',
    orange: '#EA580C',
    
    green: '#52C41A',
    magenta: '#EB2F96',
    red: '#BE123C',
    yellow: '#FADB14',
    volcano: '#FA541C',
    geekblue: '#2F54EB',
    gold: '#FAAD14',

    // colorPrimaryHover: '#F00',
    fontFamily: `PingFang SC, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans', sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol', 'Noto Color Emoji'`
  },
  // 独立组件
  components: {
    Button: {
      fontSizeLG: '14px',
    },
    Checkbox: {
      borderRadiusSM: '6px'
    },
    Tag: {
      borderRadiusSM: '200px'
    },
    Table: {
      // controlItemBgActive:'#FF0000',
      // controlItemBgActiveHover: '#FF0000',
      colorBgContainer: '#FFFFFF',
      colorBorderSecondary: colorBorder,
      borderRadiusLG: 0,
      colorPrimaryBgHover: '#F00'
      // colorText: '#475569',
      // tablePaddingHorizontal: 32,
      // tablePaddingVertical: '32px',
      // colorFillContent: '#FFFFFF',
      // colorFillAlter: '#FFFFFF',
      // colorFillSecondary: '#FFFFFF',
      // colorFillSecondarySolid: '#FFFFFF'
    },
    Pagination: {
      lineWidth: 0,
      // controlHeight: 24,
      // borderRadius: 100,
      // colorBgContainer: '#FFF',
      colorBgTextHover: 'transparent',
      colorBgTextActive: 'transparent',
    },

    Collapse: {
      lineHeight: '1em',
      paddingSM: 0,
      padding: 0,
      borderRadiusLG: 0,
      // collapseHeaderPadding: 0,
      // collapseContentPaddingHorizontal: 0,
    }
  }
}
