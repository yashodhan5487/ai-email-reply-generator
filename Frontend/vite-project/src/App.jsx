import { useState } from 'react'
import axios from "axios";
import './app.css'

import {
  Container,
  Typography,
  Box,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  CircularProgress
} from '@mui/material'


function App() {
  const [emailContent, setEmailContent] = useState('');
  const [tone, setTone] = useState('');
  const [generatedReply, setGeneratedReply] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');


  const handleSubmit = async () => {
    setLoading(true);
    setError('');
    
    try{
      const response = await axios.post("http://localhost:8080/api/email/generate",{emailContent, tone});
      setGeneratedReply(typeof response.data === 'string' ? response.data : JSON.stringify(response.data));

    }catch(error){
      setError('An error occurred while generating the reply. Please try again.');
      console.error(error);
    }finally{
      setLoading(false);
    }
  }


  return (
    <Container maxW="md" sx={{py:4}}>
      <Typography variant="h4" component="h1" gutterBottom>
        Email Reply Generator
      </Typography>
      <Box sx={{mx:3}}>
    
    <TextField 
      fullWidth
      multiline
      rows={6}
      variant="outlined"
      label="Original Email Content"
      value={emailContent || ''}
      onChange={(e) => setEmailContent(e.target.value)}
      sx={{mb:3}}
    />

    <FormControl fullWidth sx={{mb:3}}>
      <InputLabel>Tone(Optional)</InputLabel>
      <Select
      value={tone || ''}
      label={"Tone (Optional)"}
      onChange = {(e) => setTone(e.target.value)}>

        <MenuItem value="">None</MenuItem>
        <MenuItem value="Formal">Formal</MenuItem>
        <MenuItem value="Informal">Informal</MenuItem>
        <MenuItem value="Friendly">Friendly</MenuItem>
        <MenuItem value="Professional">Professional</MenuItem>
      </Select>
    </FormControl>

    <Button
      variant="contained"
      onClick={handleSubmit}
      disabled = {!emailContent || loading}
      fullWidth>
      {loading ? <CircularProgress size={24}/> : "Generate Reply"}
    </Button>

    
      </Box>

      {error && (
        <Typography color="error" sx={{mb:2}}>
          {error}
        </Typography>
      )}

      {generatedReply && (
        <Box sx={{mt:4}}>
          <Typography variant="h6" gutterBottom>
            Generated Reply:
          </Typography>
          <TextField 
            fullWidth
            multiline
            rows={6}
            variant="outlined"
            value={generatedReply || ''}
            inputProps={{readOnly:true}}/>

            <Button variant="outlined" sx={{mt:2}}
             onClick={() => navigator.clipboard.writeText(generatedReply)}>
              Copy to Clipboard
            </Button>
          </Box>
      )}

    </Container>
  )
}


export default App
